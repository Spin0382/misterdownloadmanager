package com.misterdownloadmanager.android.m3e.ui

import androidx.annotation.DrawableRes
import com.misterdownloadmanager.android.m3e.R

/** The flag of each interface language, as the desktop app shows them. */
@DrawableRes
fun mdmLanguageFlag(code: String): Int? =
    when (code.lowercase()) {
        "en" -> R.drawable.flag_gb
        "af" -> R.drawable.flag_za
        "am" -> R.drawable.flag_et
        "ar" -> R.drawable.flag_sa
        "as" -> R.drawable.flag_in
        "az" -> R.drawable.flag_az
        "be" -> R.drawable.flag_by
        "bg" -> R.drawable.flag_bg
        "bn" -> R.drawable.flag_bd
        "bs" -> R.drawable.flag_ba
        "ca" -> R.drawable.flag_es_ct
        "ca-es-valencia" -> R.drawable.flag_es
        "chr" -> R.drawable.flag_us
        "cs" -> R.drawable.flag_cz
        "cy" -> R.drawable.flag_gb_wls
        "da" -> R.drawable.flag_dk
        "de" -> R.drawable.flag_de
        "el" -> R.drawable.flag_gr
        "es" -> R.drawable.flag_es
        "es-mx" -> R.drawable.flag_mx
        "et" -> R.drawable.flag_ee
        "eu" -> R.drawable.flag_es_pv
        "fa" -> R.drawable.flag_ir
        "fi" -> R.drawable.flag_fi
        "fil" -> R.drawable.flag_ph
        "fr" -> R.drawable.flag_fr
        "fr-ca" -> R.drawable.flag_ca
        "ga" -> R.drawable.flag_ie
        "gd" -> R.drawable.flag_gb_sct
        "gl" -> R.drawable.flag_es_ga
        "gu" -> R.drawable.flag_in
        "he" -> R.drawable.flag_il
        "hi" -> R.drawable.flag_in
        "hr" -> R.drawable.flag_hr
        "hu" -> R.drawable.flag_hu
        "hy" -> R.drawable.flag_am
        "id" -> R.drawable.flag_id
        "is" -> R.drawable.flag_is
        "it" -> R.drawable.flag_it
        "ja" -> R.drawable.flag_jp
        "ka" -> R.drawable.flag_ge
        "kk" -> R.drawable.flag_kz
        "km" -> R.drawable.flag_kh
        "kn" -> R.drawable.flag_in
        "ko" -> R.drawable.flag_kr
        "kok" -> R.drawable.flag_in
        "lb" -> R.drawable.flag_lu
        "lo" -> R.drawable.flag_la
        "lt" -> R.drawable.flag_lt
        "lv" -> R.drawable.flag_lv
        "mi" -> R.drawable.flag_nz
        "mk" -> R.drawable.flag_mk
        "ml" -> R.drawable.flag_in
        "mr" -> R.drawable.flag_in
        "ms" -> R.drawable.flag_my
        "mt" -> R.drawable.flag_mt
        "nb" -> R.drawable.flag_no
        "ne" -> R.drawable.flag_np
        "nl" -> R.drawable.flag_nl
        "nn" -> R.drawable.flag_no
        "or" -> R.drawable.flag_in
        "pa" -> R.drawable.flag_in
        "pl" -> R.drawable.flag_pl
        "pt" -> R.drawable.flag_pt
        "pt-br" -> R.drawable.flag_br
        "quz" -> R.drawable.flag_pe
        "ro" -> R.drawable.flag_ro
        "ru" -> R.drawable.flag_ru
        "si" -> R.drawable.flag_lk
        "sk" -> R.drawable.flag_sk
        "sl" -> R.drawable.flag_si
        "sq" -> R.drawable.flag_al
        "sr" -> R.drawable.flag_rs
        "sr-latn" -> R.drawable.flag_rs
        "sv" -> R.drawable.flag_se
        "ta" -> R.drawable.flag_in
        "te" -> R.drawable.flag_in
        "th" -> R.drawable.flag_th
        "tr" -> R.drawable.flag_tr
        "tt" -> R.drawable.flag_ru
        "ug" -> R.drawable.flag_cn
        "uk" -> R.drawable.flag_ua
        "ur" -> R.drawable.flag_pk
        "uz" -> R.drawable.flag_uz
        "vi" -> R.drawable.flag_vn
        "zh-hans" -> R.drawable.flag_cn
        "zh-hant" -> R.drawable.flag_tw
        else -> null
    }
