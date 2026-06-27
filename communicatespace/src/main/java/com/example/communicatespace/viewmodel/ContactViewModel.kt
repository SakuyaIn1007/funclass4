package com.example.communicatespace.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.communicatespace.ItemContact
import com.example.communicatespace.pojo.GetResponse
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.HttpUrl
import okhttp3.Request
import org.jxxy.debug.common.base.BaseViewModel
import org.jxxy.debug.common.network.ApiClient
import org.jxxy.debug.common.data.PreferencesManager
import java.io.IOException

class ContactViewModel(private val prefs: PreferencesManager) : BaseViewModel() {

    private val gson = Gson()

    private val _contacts = MutableLiveData<List<ItemContact>>()
    val contacts: LiveData<List<ItemContact>> = _contacts

    fun fetchContacts(acquireType: String) {
        launchOnIO {
            try {
                val url = HttpUrl.Builder()
                    .scheme(ApiClient.SCHEME)
                    .host(ApiClient.BASE_HOST)
                    .port(ApiClient.BASE_PORT)
                    .addEncodedPathSegment("communication")
                    .addEncodedPathSegment("acquire")
                    .addQueryParameter("acquireType", acquireType)
                    .build()
                val token = prefs.token
                val request = Request.Builder()
                    .url(url)
                    .get()
                    .header("satoken", token ?: "")
                    .build()
                val response = ApiClient.client.newCall(request).execute()
                if (response.isSuccessful) {
                    val resBody = response.body?.string()
                    if (resBody != null) {
                        val responseObject = gson.fromJson(resBody, GetResponse::class.java)
                        val spaceInfos = responseObject.data
                        val updatedList = ArrayList<ItemContact>()
                        if (spaceInfos != null) {
                            spaceInfos.forEach { communicateInfo ->
                                val imgsList = gson.fromJson<List<String>>(communicateInfo.imgs)
                                var headUrl = "https://gd-hbimg.huaban.com/e31c65d6e91f54ebc43af8cdf5bbbe27ea94d958452b-I06IS4_fw658"
                                if (!communicateInfo.headimg.isNullOrEmpty()) {
                                    headUrl = communicateInfo.headimg
                                }
                                val itemContact = ItemContact(
                                    headUrl,
                                    communicateInfo.realName,
                                    communicateInfo.title,
                                    communicateInfo.type,
                                    communicateInfo.content,
                                    imgsList,
                                    communicateInfo.releaseTime,
                                    communicateInfo.like_wennum
                                )
                                updatedList.add(itemContact)
                            }
                        }
                        _contacts.postValue(updatedList)
                    }
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    inline fun <reified T> Gson.fromJson(json: String): T {
        return this.fromJson(json, object : TypeToken<T>() {}.type)
    }
}
