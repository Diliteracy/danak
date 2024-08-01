package org.onebillion.onecourse.unit.oc_diagnostics;

import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by pedroloureiro on 02/05/2018.
 */


public class OC_DiagnosticsQuestion implements Parcelable
{
    public String eventUUID;
    public List correctAnswers;
    public List<String> distractors;
    public List unitsUsed;
    public Map<String, Object> additionalInformation;
    public String result; // CORRECT, WRONG, TIMEOUT

    public OC_DiagnosticsQuestion(String eventUUID, List correctAnswers, List distractors, List unitsUsed)
    {
        this.eventUUID = eventUUID;
        this.correctAnswers = correctAnswers;
        this.distractors = distractors;
        this.unitsUsed = unitsUsed;
        this.additionalInformation = new HashMap<String, Object>();
    }

    protected OC_DiagnosticsQuestion(Parcel in) {
        eventUUID = in.readString();
        correctAnswers = in.createStringArrayList();
        distractors = in.createStringArrayList();
        additionalInformation = new HashMap<>();
        Bundle additionalInformationBundle = in.readBundle();
        for (String key : additionalInformationBundle.keySet()) {
             additionalInformation.put(key, additionalInformationBundle.get(key));
        }
        result = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(eventUUID);
        List<String> correctAnswersConverted = new ArrayList<>(correctAnswers.size());
        for (Object correctAnswer : correctAnswers) {
            correctAnswersConverted.add(correctAnswer.toString());
        }
        dest.writeStringList(correctAnswersConverted);
        dest.writeStringList(distractors);
        Bundle additionalInformationBundle = new Bundle();
        for (Map.Entry<String, Object> entry : additionalInformation.entrySet()) {
            additionalInformationBundle.putString(entry.getKey(), entry.getValue().toString());
        }
        dest.writeBundle(additionalInformationBundle);
        dest.writeString(result);
    }

    public static final Creator<OC_DiagnosticsQuestion> CREATOR = new Creator<>() {
        @Override
        public OC_DiagnosticsQuestion createFromParcel(Parcel in) {
            return new OC_DiagnosticsQuestion(in);
        }

        @Override
        public OC_DiagnosticsQuestion[] newArray(int size) {
            return new OC_DiagnosticsQuestion[size];
        }
    };
}
