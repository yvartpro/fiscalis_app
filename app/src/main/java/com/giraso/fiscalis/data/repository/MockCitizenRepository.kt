package com.giraso.fiscalis.data.repository

import com.giraso.fiscalis.data.local.TokenStore
import com.giraso.fiscalis.data.remote.AppClient
import com.giraso.fiscalis.domain.ApiResponse
import com.giraso.fiscalis.domain.model.ApplicationPayment
import com.giraso.fiscalis.domain.model.AuthPayload
import com.giraso.fiscalis.domain.model.CitizenApplication
import com.giraso.fiscalis.domain.model.CitizenProfilePayload
import com.giraso.fiscalis.domain.model.CitizenUser
import com.giraso.fiscalis.domain.model.CreateApplicationPayload
import com.giraso.fiscalis.domain.model.DocumentField
import com.giraso.fiscalis.domain.model.GovernmentDocument
import com.giraso.fiscalis.domain.model.InvoiceRecord
import com.giraso.fiscalis.domain.model.LoginRequest
import com.giraso.fiscalis.domain.model.PaymentStatusPayload
import com.giraso.fiscalis.domain.model.RegisterRequest
import com.giraso.fiscalis.utils.safeApiCall
import kotlinx.coroutines.delay
import kotlinx.serialization.json.JsonObject

class MockCitizenRepository(
    private val appClient: AppClient,
    private val tokenStore: TokenStore,
) : CitizenRepository {
    private val applications = mutableListOf<CitizenApplication>()
    private val paymentChecks = mutableMapOf<String, Int>()
    private var nextApplicationId = 3004

    override fun hasSession(): Boolean = tokenStore.token().isNullOrBlank().not()

    override fun logout() = tokenStore.clear()

    override suspend fun register(
        fullname: String,
        nationalId: String,
        phone: String,
        password: String,
    ): Result<ApiResponse<AuthPayload>> = safeApiCall {
        appClient.register(RegisterRequest(fullname, nationalId, phone, password)).also(::storeToken)
    }

    override suspend fun login(phone: String, password: String): Result<ApiResponse<AuthPayload>> = safeApiCall {
        appClient.login(LoginRequest(phone, password)).also(::storeToken)
    }

    override suspend fun getProfile(): Result<ApiResponse<CitizenProfilePayload>> {
        delay(MOCK_DELAY_MS)
        return ok(CitizenProfilePayload(
            citizen = CitizenUser(
                uuid = "mock-uuid-user",
                fullName = "Utilisateur Mock",
                phone = "69000000",
                nationalId = "CNI-MOCK-123"
            )
        ))
    }

    override suspend fun documents(): Result<ApiResponse<List<GovernmentDocument>>> {
        delay(MOCK_DELAY_MS)
        return ok(mockDocuments)
    }

    override suspend fun createApplication(
        serviceCode: String,
        formData: JsonObject,
    ): Result<ApiResponse<CreateApplicationPayload>> {
        delay(MOCK_DELAY_MS)
        val document = mockDocuments.firstOrNull { it.code == serviceCode } ?: mockDocuments.first()
        val id = nextApplicationId++
        val uuid = "mock-uuid-$id"
        val application = CitizenApplication(
            uuid = uuid,
            receiptNumberSnake = "GVP-2026-MOCK-$id",
            status = "pending_payment",
            serviceName = document.name,
            serviceCode = document.code,
            amountSats = document.sats,
            service = document,
        )
        applications.add(0, application)
        paymentChecks[uuid] = 0
        
        val payload = CreateApplicationPayload(
            application = application,
            payment = ApplicationPayment(
                paymentRequest = sampleInvoice(id),
                amountSats = document.sats,
                expiresAt = "2026-06-06T12:05:47Z"
            )
        )
        return ok(payload, "Demande mock creee")
    }

    override suspend fun getReceipt(uuid: String): Result<ApiResponse<CreateApplicationPayload>> {
        delay(MOCK_DELAY_MS)
        val app = applications.find { it.uuid == uuid } ?: return Result.failure(Exception("Not found"))
        val payload = CreateApplicationPayload(
            application = app,
            payment = ApplicationPayment(
                paymentRequest = sampleInvoice(3000),
                amountSats = app.amountSats ?: 0,
            )
        )
        return ok(payload)
    }

    override suspend fun paymentStatus(uuid: String): Result<ApiResponse<PaymentStatusPayload>> {
        delay(MOCK_DELAY_MS)
        val checks = paymentChecks.getOrDefault(uuid, 0) + 1
        paymentChecks[uuid] = checks

        val status = if (checks >= 2) "PAID" else "pending_payment"
        if (status == "PAID") {
            val index = applications.indexOfFirst { it.uuid == uuid }
            if (index >= 0) {
                applications[index] = applications[index].copy(
                    status = "ready",
                    downloadUrl = downloadUrl(uuid),
                )
            }
        }

        return ok(PaymentStatusPayload(status))
    }

    override suspend fun userApplications(): Result<ApiResponse<List<CitizenApplication>>> {
        delay(MOCK_DELAY_MS)
        return ok(applications.ifEmpty { starterApplications })
    }

    override fun downloadUrl(uuid: String): String =
        "https://mock.fiscalis.local/applications/$uuid/download"

    private fun storeToken(response: ApiResponse<AuthPayload>) {
        response.data?.token?.takeIf { it.isNotBlank() }?.let(tokenStore::saveToken)
    }

    private fun <T> ok(data: T, message: String? = null): Result<ApiResponse<T>> =
        Result.success(ApiResponse(success = true, message = message, data = data))

    private companion object {
        const val MOCK_DELAY_MS = 250L

        val mockDocuments = listOf(
            GovernmentDocument(
                id = 1,
                code = "RESIDENCE_CERT",
                name = "Certificat de residence",
                description = "Document communal confirmant votre adresse actuelle.",
                sats = 5000,
                formFields = listOf(
                    DocumentField(key = "commune", label = "Commune"),
                    DocumentField(key = "quartier", label = "Quartier"),
                    DocumentField(key = "adresse", label = "Adresse"),
                ),
            ),
            GovernmentDocument(
                id = 2,
                code = "BIRTH_CERT",
                name = "Extrait d'acte de naissance",
                description = "Copie officielle des informations de naissance.",
                sats = 7000,
                formFields = listOf(
                    DocumentField(key = "birth_date", label = "Date de naissance", type = "date"),
                    DocumentField(key = "birth_place", label = "Lieu de naissance"),
                    DocumentField(key = "father_name", label = "Nom du pere"),
                    DocumentField(key = "mother_name", label = "Nom de la mere"),
                ),
            ),
            GovernmentDocument(
                id = 3,
                code = "CASIER_JUDICIAIRE",
                name = "Attestation de bonne conduite",
                description = "Attestation administrative pour dossier professionnel ou scolaire.",
                sats = 10000,
                formFields = listOf(
                    DocumentField(key = "purpose", label = "Motif de la demande", type = "textarea"),
                    DocumentField(key = "phone", label = "Telephone", type = "phone"),
                ),
            ),
        )

        val starterApplications = listOf(
            CitizenApplication(
                uuid = "mock-uuid-3001",
                receiptNumberSnake = "GVP-2026-MOCK-3001",
                status = "ready",
                serviceName = mockDocuments[0].name,
                serviceCode = mockDocuments[0].code,
                amountSats = mockDocuments[0].sats,
                downloadUrl = "https://bitcoin.org/bitcoin.pdf",
            ),
            CitizenApplication(
                uuid = "mock-uuid-3002",
                receiptNumberSnake = "GVP-2026-MOCK-3002",
                status = "processing",
                serviceName = mockDocuments[1].name,
                serviceCode = mockDocuments[1].code,
                amountSats = mockDocuments[1].sats,
            ),
        )

        fun sampleInvoice(applicationId: Int): String =
            "lnbc20n1p4z8h5usp5khneuza7fg6954l7vmcq4e5ztrah0977fn2trv0uvhtc2e5jtqwspp53835yaqvlkdczmqcxmrks4w3wqw4tl4r0sv6mk0zwaufyra6wsfshp5uwcvgs5clswpfxhm7nyfjmaeysn6us0yvjdexn9yjkv3k7zjhp2sxq9z0rgqcqpnrzjq0xp6zfjhwvmq6tltd09jcdc82ml6eh3alzvnaw8httxcx7tu78syrvfkqqqm0qqqyqqqqlgqqqvx5qqjq9qxpqysgq5v59tflqacte9ld97tsa8lfz9txruhuwtjxszr0n8weyn79lzrmx3f7k3dcpwn6jjg75yjt3mmre8exw4l0s0tkn3pwty4qyllwmczspp4xep9"
    }
}

class MockInvoiceRepo : InvoiceRepo {
    private val invoices = mutableListOf(
        InvoiceRecord(
            paymentRequest = "lnbc20n1p4z8h5usp5khneuza7fg6954l7vmcq4e5ztrah0977fn2trv0uvhtc2e5jtqwspp53835yaqvlkdczmqcxmrks4w3wqw4tl4r0sv6mk0zwaufyra6wsfshp5uwcvgs5clswpfxhm7nyfjmaeysn6us0yvjdexn9yjkv3k7zjhp2sxq9z0rgqcqpnrzjq0xp6zfjhwvmq6tltd09jcdc82ml6eh3alzvnaw8httxcx7tu78syrvfkqqqm0qqqyqqqqlgqqqvx5qqjq9qxpqysgq5v59tflqacte9ld97tsa8lfz9txruhuwtjxszr0n8weyn79lzrmx3f7k3dcpwn6jjg75yjt3mmre8exw4l0s0tkn3pwty4qyllwmczspp4xep9",
            description = "Document Fiscalis demo",
            tokens = 500,
            createdAt = "2026-06-06T09:00:00Z",
            id = "mock-invoice-1",
            isConfirmed = true,
        ),
    )

    override suspend fun createInvoice(totalSats: Int, description: String): Result<InvoiceRecord> {
        delay(250)
        val invoice = InvoiceRecord(
            paymentRequest = "lnbc20n1p4z8h5usp5khneuza7fg6954l7vmcq4e5ztrah0977fn2trv0uvhtc2e5jtqwspp53835yaqvlkdczmqcxmrks4w3wqw4tl4r0sv6mk0zwaufyra6wsfshp5uwcvgs5clswpfxhm7nyfjmaeysn6us0yvjdexn9yjkv3k7zjhp2sxq9z0rgqcqpnrzjq0xp6zfjhwvmq6tltd09jcdc82ml6eh3alzvnaw8httxcx7tu78syrvfkqqqm0qqqyqqqqlgqqqvx5qqjq9qxpqysgq5v59tflqacte9ld97tsa8lfz9txruhuwtjxszr0n8weyn79lzrmx3f7k3dcpwn6jjg75yjt3mmre8exw4l0s0tkn3pwty4qyllwmczspp4xep9",
            description = description,
            tokens = totalSats,
            createdAt = "2026-06-06T09:30:00Z",
            id = "mock-invoice-${invoices.size + 1}",
            isConfirmed = false,
        )
        invoices.add(0, invoice)
        return Result.success(invoice)
    }

    override suspend fun getInvoices(): Result<List<InvoiceRecord>> {
        delay(250)
        return Result.success(invoices)
    }
}
