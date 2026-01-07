package com.simats.gcode.tutorial;

import android.os.Parcel;
import android.os.Parcelable;
import com.simats.gcode.R;

public class TutorialSlide implements Parcelable {

    private final String title;
    private final String description;
    private final int image;

    public TutorialSlide(String title, String description, int image) {
        this.title = title;
        this.description = description;
        this.image = image;
    }

    protected TutorialSlide(Parcel in) {
        title = in.readString();
        description = in.readString();
        image = in.readInt();
    }

    public static final Creator<TutorialSlide> CREATOR = new Creator<TutorialSlide>() {
        @Override
        public TutorialSlide createFromParcel(Parcel in) {
            return new TutorialSlide(in);
        }

        @Override
        public TutorialSlide[] newArray(int size) {
            return new TutorialSlide[size];
        }
    };

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getImage() {
        return image;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(title);
        dest.writeString(description);
        dest.writeInt(image);
    }
}
