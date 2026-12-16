package net.gbs.gbsassettracking.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ResponseStatus (
    @SerializedName("isSuccess"     ) var isSuccess     : Boolean? = null,
    @SerializedName("statusMessage" ) var statusMessage : String?  = null,
    @SerializedName("errorMessage"  ) var errorMessage  : String?  = null
)