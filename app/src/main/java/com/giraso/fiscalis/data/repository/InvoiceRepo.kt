package com.giraso.fiscalis.data.repository

import com.giraso.fiscalis.data.remote.AppClient
import com.giraso.fiscalis.domain.model.InvoiceRecord
import com.giraso.fiscalis.domain.model.InvoiceRequest
import com.giraso.fiscalis.utils.safeApiCall

interface InvoiceRepo {
    suspend fun createInvoice(totalSats: Int, description: String): Result<InvoiceRecord>
    suspend fun getInvoices(): Result<List<InvoiceRecord>>
}

class InvoiceRepoImpl(
    private val appClient: AppClient,
) : InvoiceRepo {
    override suspend fun createInvoice(totalSats: Int, description: String): Result<InvoiceRecord> =
        safeApiCall { appClient.createInvoice(InvoiceRequest(sats = totalSats, description = description)) }

    override suspend fun getInvoices(): Result<List<InvoiceRecord>> =
        safeApiCall { appClient.getInvoices() }
}
