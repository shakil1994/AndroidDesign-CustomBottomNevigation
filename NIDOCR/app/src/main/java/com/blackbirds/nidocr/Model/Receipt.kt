package com.blackbirds.nidocr.Model

data class Receipt(val walletNumber: String,
                   val emsId: String,
                   val studentName: String,
                   val transactionId: String,
                   val dateTime: String,
                   val amount: String)
