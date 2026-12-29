package com.monetcarlos.monetsu.manager

import androidx.annotation.StringRes

internal enum class ServiceSubjectGender(@StringRes val label: Int) {
    FEMALE(R.string.ms_gender_female),
    MALE(R.string.ms_gender_male),
    UNSET(R.string.ms_gender_unset);

    companion object {
        // Previous saved or imported values remain readable but no longer appear.
        fun fromStored(value: String?): ServiceSubjectGender =
            entries.firstOrNull { it.name == value } ?: UNSET
    }
}
