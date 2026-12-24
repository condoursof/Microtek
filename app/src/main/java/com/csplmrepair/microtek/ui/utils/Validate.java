package com.csplmrepair.microtek.ui.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import kotlin.text.Regex;

public class Validate {
    private Validate(){}
    public static String msg;
    public static boolean remarkValidation(String remark){
        if(remark== null){
            msg = "Remark is required, msg can't be null";
            return false;
        }

        if(remark.isEmpty()){
            msg = "Remark is required, msg can't be empty";
            return false;
        }

        if(containsSpecialChars(remark)){
            msg = "Remark contains either double quote(\"), single quote('), ampersand(&) or dollar sign($).";
            return false;
        }

        return true;
    }


    public static boolean containsSpecialCharacters(String remark) {
        Pattern pattern = Pattern.compile("[\"'\\$]");
        Matcher matcher = pattern.matcher(remark);
        return matcher.find();
    }
    public static boolean containsSpecialChars(String input) {
        return input.matches(".*[\"'$&].*");
    }
}
