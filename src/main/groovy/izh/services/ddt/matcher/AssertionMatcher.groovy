package izh.services.ddt.matcher

/**
 * 
 * @author yzhu02
 *
 */
enum AssertionMatcher {

    notNull,
    empty, //Examined Collection value to be empty
    notEmpty, //Examined Collection value NOT to be empty
    hasSize, //Examined Collection value to HAS size of
    startsWith, //Examined String value to startsWith
    endsWith, //Examined String value to endsWith
    equalsIgnoreCase, //Examined String value to equalsIgnoreCase
    stringContains, //Examined String value to contain substring of
    hasElement,
    containsInOrder,
    containsInAnyOrder,
    hasKey,
    hasValue,
    isOneOf, //Examined String value is one of given String arguments
    asStringsIn, //Examined comma separated String value into String list/array, and expected to be in given String arguments
    regex
}
