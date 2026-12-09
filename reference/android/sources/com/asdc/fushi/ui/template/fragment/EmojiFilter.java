package com.asdc.fushi.ui.template.fragment;

import android.text.InputFilter;
import android.text.Spanned;
import com.asdc.fushi.utils.StringUtil;

/* loaded from: classes.dex */
public class EmojiFilter implements InputFilter {
    private boolean isEmojiCharacter(int i) {
        return !(i == 0 || i == 9 || i == 10 || i == 13 || ((i >= 32 && i <= 55295) || ((i >= 57344 && i <= 65533) || i >= 65536))) || i == 169 || i == 174 || i == 8482 || i == 12336 || (i >= 9654 && i <= 10175) || i == 9000 || ((i >= 9193 && i <= 9210) || ((i >= 126976 && i <= 131071) || ((i >= 9986 && i <= 10160) || (i >= 128513 && i <= 128591))));
    }

    @Override // android.text.InputFilter
    public CharSequence filter(CharSequence charSequence, int i, int i2, Spanned spanned, int i3, int i4) {
        return filterEmoji(charSequence);
    }

    private boolean containsEmoji(String str) {
        if (StringUtil.isEmpty(str)) {
            return false;
        }
        for (int i = 0; i < str.length(); i++) {
            if (isEmojiCharacter(str.codePointAt(i))) {
                return true;
            }
        }
        return false;
    }

    private CharSequence filterEmoji(CharSequence charSequence) {
        if (!containsEmoji(charSequence.toString())) {
            return charSequence;
        }
        int length = charSequence.length();
        StringBuilder sb = null;
        for (int i = 0; i < length; i++) {
            char charAt = charSequence.charAt(i);
            if (!isEmojiCharacter(charAt)) {
                if (sb == null) {
                    sb = new StringBuilder(charSequence.length());
                }
                sb.append(charAt);
            }
        }
        return sb == null ? "" : sb;
    }
}
