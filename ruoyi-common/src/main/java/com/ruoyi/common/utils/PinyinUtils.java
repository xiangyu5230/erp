package com.ruoyi.common.utils;

import net.sourceforge.pinyin4j.PinyinHelper;
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType;
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat;
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType;
import net.sourceforge.pinyin4j.format.exception.BadHanyuPinyinOutputFormatCombination;

/**
 * 拼音工具类
 */
public class PinyinUtils
{
    private static final HanyuPinyinOutputFormat FORMAT = new HanyuPinyinOutputFormat();

    static
    {
        FORMAT.setCaseType(HanyuPinyinCaseType.UPPERCASE);
        FORMAT.setToneType(HanyuPinyinToneType.WITHOUT_TONE);
    }

    /**
     * 取字符串前 count 个字符，每个字符转换为首字母大写；
     * 汉字走 pinyin4j，英文/数字直接大写保留；
     * 若可提取的字符不足 count，用 'X' 补齐。
     */
    public static String firstLetters(String text, int count)
    {
        StringBuilder sb = new StringBuilder();
        if (text != null)
        {
            int len = text.length();
            for (int i = 0; i < len && sb.length() < count; i++)
            {
                char ch = text.charAt(i);
                Character letter = firstLetter(ch);
                if (letter != null)
                {
                    sb.append(letter);
                }
            }
        }
        while (sb.length() < count)
        {
            sb.append('X');
        }
        return sb.toString();
    }

    private static Character firstLetter(char ch)
    {
        if (ch >= '0' && ch <= '9')
        {
            return ch;
        }
        if (ch >= 'A' && ch <= 'Z')
        {
            return ch;
        }
        if (ch >= 'a' && ch <= 'z')
        {
            return Character.toUpperCase(ch);
        }
        if (ch >= 0x4E00 && ch <= 0x9FA5)
        {
            try
            {
                String[] pinyins = PinyinHelper.toHanyuPinyinStringArray(ch, FORMAT);
                if (pinyins != null && pinyins.length > 0 && pinyins[0].length() > 0)
                {
                    return pinyins[0].charAt(0);
                }
            }
            catch (BadHanyuPinyinOutputFormatCombination e)
            {
                return null;
            }
        }
        return null;
    }
}
