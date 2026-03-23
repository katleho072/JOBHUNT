package com.example.jobhunt.data.api
import com.google.gson.*
import com.google.gson.reflect.TypeToken
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type

class ApiResponseTypeAdapter<T> : JsonDeserializer<ApiResponse<T>> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): ApiResponse<T> {
        val jsonObject = json.asJsonObject

        val success = jsonObject.get("success").asBoolean
        val message = jsonObject.get("message")?.asString
        val error = jsonObject.get("error")?.asString

        // Extract data based on the actual type T
        val dataElement = jsonObject.get("data")

        return if (dataElement != null && !dataElement.isJsonNull) {
            // Get the actual type of T
            val typeToken = TypeToken.getParameterized(
                ApiResponse::class.java,
                getDataClassType(typeOfT)
            ).type

            val data = context.deserialize<T>(dataElement, getDataClassType(typeOfT))
            ApiResponse(success, data, message, error)
        } else {
            ApiResponse(success, null, message, error)
        }
    }

    private fun getDataClassType(type: Type): Type {
        // Extract T from ApiResponse<T>
        return (type as? ParameterizedType)?.actualTypeArguments?.getOrNull(0)
            ?: Any::class.java
    }
}
