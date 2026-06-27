
package org.jxxy.debug.Entity
import android.os.Parcel
import android.os.Parcelable

data class Information(
    val type: String,
    val content: String,
    val teacher: String,
    val date: String
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString()!!,
        parcel.readString()!!,
        parcel.readString()!!,
        parcel.readString()!!
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(type)
        parcel.writeString(content)
        parcel.writeString(teacher)
        parcel.writeString(date)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<Information> {
        override fun createFromParcel(parcel: Parcel): Information {
            return Information(parcel)
        }

        override fun newArray(size: Int): Array<Information?> {
            return arrayOfNulls(size)
        }
    }
}