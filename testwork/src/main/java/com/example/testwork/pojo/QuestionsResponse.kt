package com.example.testwork.pojo

import android.os.Parcel
import android.os.Parcelable

data class QuestionsResponse(
    val code: Int,
    val message: String,
    val data: List<Question>
)

data class Question(
    val questionId: Int,
    val courseType: Int,
    val showType: Int,
    val content: String,
    val chooses: String,
    val answers: String,
    val publishTeacherId: Int
)

data class QuestionFormatted(
    val questionId: Int,
    val courseType: Int,
    val showType: Int,
    val content: String,
    val chooses: List<String>,
    val answers: List<String>,
    val publishTeacherId: Int,
    val questionImg:Int?
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readString() ?: "",
        parcel.createStringArrayList() ?: emptyList(),
        parcel.createStringArrayList() ?: emptyList(),
        parcel.readInt(),
        parcel.readInt()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(questionId)
        parcel.writeInt(courseType)
        parcel.writeInt(showType)
        parcel.writeString(content)
        parcel.writeStringList(chooses)
        parcel.writeStringList(answers)
        parcel.writeInt(publishTeacherId)
        if (questionImg != null) {
            parcel.writeInt(questionImg)
        }
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<QuestionFormatted> {
        override fun createFromParcel(parcel: Parcel): QuestionFormatted {
            return QuestionFormatted(parcel)
        }

        override fun newArray(size: Int): Array<QuestionFormatted?> {
            return arrayOfNulls(size)
        }
    }
}