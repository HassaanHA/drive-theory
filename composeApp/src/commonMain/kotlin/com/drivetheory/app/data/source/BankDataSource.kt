package com.drivetheory.app.data.source

import com.drivetheory.app.data.dto.BankDto
import com.drivetheory.app.resources.Res
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.ExperimentalResourceApi

/** Reads a country's bundled bank file. No network: the questions ship inside the app. */
class BankDataSource(
    private val json: Json,
) {

    @OptIn(ExperimentalResourceApi::class)
    suspend fun read(countryCode: String): BankDto {
        val bytes = Res.readBytes("files/$countryCode/bank.json")
        return json.decodeFromString(BankDto.serializer(), bytes.decodeToString())
    }
}
