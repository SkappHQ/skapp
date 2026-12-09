package com.skapp.community.common.constant;

import com.skapp.community.common.util.Validation;
import lombok.experimental.UtilityClass;

import java.util.List;
import java.util.regex.Pattern;

@UtilityClass
public class ValidationConstant {

	public static final Pattern LIKE_WILDCARD_PATTERN = Pattern.compile("([\\\\%_])");

	public static final Pattern MULTIPLE_WHITESPACE_PATTERN = Pattern.compile("[\\s\\u00A0]+");

	public static final Pattern DIACRITIC_MARK_PATTERN = Pattern.compile("\\p{M}+");

	public static final Pattern EMAIL_PATTERN = Pattern.compile(Validation.EMAIL_REGEX);

	/**
	 * This pattern validates the hexadecimal color code should consist of letters A-F and
	 * a-f and numbers 0-9 with length 6 to 8
	 */

	public static final String HEXA_DECIMAL_VALIDATION_PATTERN = "^#([A-Fa-f0-9]{6,8})$";

	public static final String TIME_ZONE_VALIDATION_PATTERN = "^[a-zA-Z]+/[a-zA-Z]+$";

	/**
	 * this regex is designed to match a sequence of one or more characters that consists
	 * of alphabets (both uppercase & lowercase), numbers (0-9), whitespaces and
	 * below-mentioned special characters dash (-), underscore(_), Ampersand(&), Forward
	 * slash (/), Pipe (|), Open & Close Bracket ( [ ] )
	 */
	public static final String JOB_FAMILY_NAME_TITLE_REGEX = "[a-zA-Z\\d\\s-_&/|\\[\\]]+";

	public static final Pattern STORED_FILE_NAME_PATTERN = Pattern.compile("^[A-Za-z0-9_-][A-Za-z0-9._-]{0,254}$");

	public static final Pattern STORED_FILE_EXTENSION_PATTERN = Pattern.compile("^[A-Za-z0-9]{1,10}$");

	public static final int MIN_PASSWORD_LENGTH = 8;

	public static final int MAX_SIGN_UP_PASSWORD_LENGTH = 50;

	public static final List<Pattern> PASSWORD_REQUIRED_CHARACTER_PATTERNS = List.of(Pattern.compile("[a-z]"),
			Pattern.compile("[A-Z]"), Pattern.compile("[0-9]"),
			Pattern.compile("[!@#$%^&*(),.?\":{}|<>~'`\\-_=+\\\\\\[\\];]"));

	public static final List<String> MICROSOFT_MAIL_PROVIDERS = List.of("outlook", "mx", "office365");

}
