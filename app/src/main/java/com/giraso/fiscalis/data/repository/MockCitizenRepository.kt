package com.giraso.fiscalis.data.repository

import com.giraso.fiscalis.data.local.TokenStore
import com.giraso.fiscalis.domain.ApiResponse
import com.giraso.fiscalis.domain.model.ApplicationPayment
import com.giraso.fiscalis.domain.model.AuthPayload
import com.giraso.fiscalis.domain.model.CitizenApplication
import com.giraso.fiscalis.domain.model.CitizenUser
import com.giraso.fiscalis.domain.model.DocumentField
import com.giraso.fiscalis.domain.model.GovernmentDocument
import com.giraso.fiscalis.domain.model.InvoiceRecord
import com.giraso.fiscalis.domain.model.PaymentStatusPayload
import kotlinx.coroutines.delay
import kotlinx.serialization.json.JsonObject

class MockCitizenRepository(
    private val tokenStore: TokenStore,
) : CitizenRepository {
    private val applications = mutableListOf<CitizenApplication>()
    private val paymentChecks = mutableMapOf<Int, Int>()
    private var nextApplicationId = 3004

    override fun hasSession(): Boolean = tokenStore.token().isNullOrBlank().not()

    override fun logout() = tokenStore.clear()

    override suspend fun register(
        fullname: String,
        nationalId: String,
        phone: String,
        password: String,
    ): Result<ApiResponse<AuthPayload>> {
        delay(MOCK_DELAY_MS)
        return authenticate(
            fullname = fullname.ifBlank { "Utilisateur Fiscalis" },
            nationalId = nationalId.ifBlank { "CNI-000000" },
            phone = phone,
        )
    }

    override suspend fun login(phone: String, password: String): Result<ApiResponse<AuthPayload>> {
        delay(MOCK_DELAY_MS)
        return authenticate(
            fullname = "Demo Fiscalis",
            nationalId = "CNI-1994-257",
            phone = phone.ifBlank { "79999999" },
        )
    }

    override suspend fun documents(): Result<ApiResponse<List<GovernmentDocument>>> {
        delay(MOCK_DELAY_MS)
        return ok(mockDocuments)
    }

    override suspend fun createApplication(
        documentId: Int,
        formData: JsonObject,
    ): Result<ApiResponse<CitizenApplication>> {
        delay(MOCK_DELAY_MS)
        val document = mockDocuments.firstOrNull { it.id == documentId } ?: mockDocuments.first()
        val id = nextApplicationId++
        val application = CitizenApplication(
            id = id,
            applicationId = "FISC-$id",
            status = "PENDING_PAYMENT",
            document = document,
            formData = formData,
            payment = ApplicationPayment(
                paymentRequest = sampleInvoice(id),
                amountSats = 1280,
                amountBif = document.priceBif,
            ),
            amountSats = 1280,
            amountBif = document.priceBif,
        )
        applications.add(0, application)
        paymentChecks[id] = 0
        return ok(application, "Demande mock creee")
    }

    override suspend fun paymentStatus(applicationId: Int): Result<ApiResponse<PaymentStatusPayload>> {
        delay(MOCK_DELAY_MS)
        val checks = paymentChecks.getOrDefault(applicationId, 0) + 1
        paymentChecks[applicationId] = checks

        val status = if (checks >= 2) "PAID" else "PENDING_PAYMENT"
        if (status == "PAID") {
            val index = applications.indexOfFirst { it.id == applicationId }
            if (index >= 0) {
                applications[index] = applications[index].copy(
                    status = "READY",
                    downloadUrl = downloadUrl(applicationId),
                )
            }
        }

        return ok(PaymentStatusPayload(status))
    }

    override suspend fun userApplications(): Result<ApiResponse<List<CitizenApplication>>> {
        delay(MOCK_DELAY_MS)
        return ok(applications.ifEmpty { starterApplications })
    }

    override fun downloadUrl(applicationId: Int): String =
        "https://mock.fiscalis.local/applications/$applicationId/download"

    private fun authenticate(fullname: String, nationalId: String, phone: String): Result<ApiResponse<AuthPayload>> {
        val token = "mock-token-${phone.takeLast(4)}"
        tokenStore.saveToken(token)
        return ok(
            AuthPayload(
                token = token,
                user = CitizenUser(
                    id = 1,
                    fullname = fullname,
                    nationalId = nationalId,
                    phone = phone,
                ),
            ),
            "Session mock ouverte",
        )
    }

    private fun <T> ok(data: T, message: String? = null): Result<ApiResponse<T>> =
        Result.success(ApiResponse(success = true, message = message, data = data))

    private companion object {
        const val MOCK_DELAY_MS = 250L

        val mockDocuments = listOf(
            GovernmentDocument(
                id = 1,
                name = "Certificat de residence",
                description = "Document communal confirmant votre adresse actuelle.",
                priceBif = 5000,
                memo = "Residence",
                fields = listOf(
                    DocumentField(key = "commune", label = "Commune", placeholder = "Mukaza"),
                    DocumentField(key = "quartier", label = "Quartier", placeholder = "Rohero"),
                    DocumentField(key = "adresse", label = "Adresse", placeholder = "Avenue et numero"),
                ),
            ),
            GovernmentDocument(
                id = 2,
                name = "Extrait d'acte de naissance",
                description = "Copie officielle des informations de naissance.",
                priceBif = 7000,
                fields = listOf(
                    DocumentField(key = "birth_date", label = "Date de naissance", type = "date", placeholder = "JJ/MM/AAAA"),
                    DocumentField(key = "birth_place", label = "Lieu de naissance", placeholder = "Bujumbura"),
                    DocumentField(key = "father_name", label = "Nom du pere"),
                    DocumentField(key = "mother_name", label = "Nom de la mere"),
                ),
            ),
            GovernmentDocument(
                id = 3,
                name = "Attestation de bonne conduite",
                description = "Attestation administrative pour dossier professionnel ou scolaire.",
                priceBif = 10000,
                fields = listOf(
                    DocumentField(key = "purpose", label = "Motif de la demande", type = "textarea"),
                    DocumentField(key = "phone", label = "Telephone", type = "phone", placeholder = "79 000 000"),
                ),
            ),
        )

        val starterApplications = listOf(
            CitizenApplication(
                id = 3001,
                applicationId = "FISC-3001",
                status = "READY",
                document = mockDocuments[0],
                downloadUrl = "https://bitcoin.org/bitcoin.pdf",
            ),
            CitizenApplication(
                id = 3002,
                applicationId = "FISC-3002",
                status = "PROCESSING",
                document = mockDocuments[1],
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
