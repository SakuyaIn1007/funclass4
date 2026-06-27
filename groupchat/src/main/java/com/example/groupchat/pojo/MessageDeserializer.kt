package com.example.groupchat.pojo

import android.provider.ContactsContract
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.*
import java.lang.reflect.Type

class MessageResponseDeserializer : JsonDeserializer<MessageResponse> {
    override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): MessageResponse {
        val jsonObject = json.asJsonObject
        val code = jsonObject.get("code").asInt
        val message = jsonObject.get("message").asString
        val dataElement = jsonObject.get("data")

        val data: Any? = when {
            dataElement.isJsonObject -> context.deserialize(dataElement, ContactsContract.Data::class.java)
            dataElement.isJsonPrimitive && dataElement.asJsonPrimitive.isNumber -> dataElement.asInt
            else -> null
        }

        return MessageResponse(code, message, data)
    }
}