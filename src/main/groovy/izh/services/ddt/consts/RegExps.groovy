package izh.services.ddt.consts;

import java.util.regex.Pattern;

/**
 * 
 * @author yzhu02
 *
 */
abstract class RegExps {

//    static final Pattern PATTERN_INCLUDE_WITH_OVERWRITE = Pattern.compile("\"\\s*${ConfigConsts.KEY_INCLUDE}\\s*=\\s*([^\"\\s<]+)(\\s*<<\\s*(\\{[^\"<]+\\}))?\\s*\"");

    static final String REGEX_FUNC_WITH_PARAM = "(\")?((#?)(#([a-zA-Z_]\\w*)\\(([^\\(\\)]*)\\)))(\")?";
    static final Pattern PATTERN_FUNC_WITH_PARAM = Pattern.compile(REGEX_FUNC_WITH_PARAM);

    static final String REGEX_VARIABLE_WITH_OVERWRITE = "(\")?\\s*((\\\$?)(\\\$\\{\\s*([^\"\\s<\\\$\\{\\}#]+)\\s*\\}(\\s*<<\\s*(\\{[^\"<\\\$#]+\\}))?))\\s*(\")?";
    static final Pattern PATTERN_VARIABLE_WITH_OVERWRITE = Pattern.compile(REGEX_VARIABLE_WITH_OVERWRITE);

    static final String REGEX_INCLUDE_WITH_OVERWRITE = "(\")?\\s*((%)?%(([a-zA-Z_]\\w*)-)?${DataConsts.DIRECTIVE_INCLUDE_TOKEN}%\\s*=\\s*([^\"\\s<]+)(\\s*<<\\s*(\\{[^\"<]+\\}))?)\\s*(\")?";
    static final Pattern PATTERN_INCLUDE_WITH_OVERWRITE = Pattern.compile(REGEX_INCLUDE_WITH_OVERWRITE);

}
