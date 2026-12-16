package net.gbs.gbsassettracking.tools

import android.content.ContentValues.TAG
import android.util.Log
import net.gbs.gbsassettracking.R
import net.gbs.gbsassettracking.data.remote.dto.BaseResponse
import net.gbs.gbsassettracking.data.remote.dto.LoginResponse
import net.gbs.gbsassettracking.domain.model.DataResult
import net.gbs.gbsassettracking.domain.model.ResponseMessage
import net.gbs.gbsassettracking.tools.Tools.toText
import retrofit2.Response

class ResponseDataHandler {
    suspend operator fun <T, E> invoke(
        apiCall: suspend () -> Response<BaseResponse<T>>,
        mapper: (T) -> E
    ): DataResult<E> {

        return try {
            val response = apiCall()
            Log.d("StartTrackingFragment", "observeUpdateAssetConditions: ${response.isSuccessful}")
            if (response.isSuccessful) {

                val body = response.body()

                if (body?.responseStatus?.isSuccess == true) {

                    val data = body.data
                    DataResult.Success(
                        data = mapper(data),
                        message = ResponseMessage.Dynamic(body.responseStatus.statusMessage!!)
                    )
                } else {
                    DataResult.Error(
                        ResponseMessage.Dynamic(
                            body?.responseStatus?.statusMessage
                                ?: "Something went wrong"
                        )
                    )
                }

            } else {
                DataResult.Error(
                    ResponseMessage.Resource(R.string.something_went_wrong)
                )
            }

        } catch (e: Exception) {
            Log.d(TAG, "invoke: ${e.message}")
            DataResult.Error(
                ResponseMessage.Resource(R.string.something_went_wrong)
            )
        }
    }
}