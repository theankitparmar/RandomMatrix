package com.demo.randommatrix.data.model

import com.google.gson.annotations.SerializedName

/**
 * Models for the APIS.guru directory response
 */

data class ApiProvider(
    val added: String?,
    val preferred: String?,
    val versions: Map<String, ApiVersion>?
)

data class ApiVersion(
    val added: String?,
    val info: ApiInfo?,
    val updated: String?,
    val swaggerUrl: String?,
    val swaggerYamlUrl: String?,
    val openapiVer: String?,
    val link: String?
)

data class ApiInfo(
    val title: String?,
    val description: String?,
    val version: String?,
    @SerializedName("x-logo") val logo: ApiLogo?,
    @SerializedName("x-providerName") val providerName: String?
)

data class ApiLogo(
    val url: String?,
    val backgroundColor: String?
)

/**
 * A flattened model for easier UI display
 */
data class ApiItem(
    val id: String,
    val title: String,
    val description: String,
    val logoUrl: String?,
    val provider: String
)
