package izh.services.ddt.extracted

/**
 * 
 * @author yzhu02
 *
 */
class ReplaceableExpr {

    /**
     * <pre>
     * Represent entire text (quoted or not quoted) to be replaced.
     * It can be variables with overwrite:
     *   ${variable.name}
     *   "$${variable.name}"
     *   ${variable.name} << {overwrite.name: overwrite.value}
     *   "$${variable.name} << {overwrite.name: overwrite.value}"
     * or includes with overwrite:
     *   "%include%=/dir/included_file.json"
     *   "%include%=/dir/included_file.json << {overwrite.name: overwrite.value}"
     *   "%%include%=/dir/included_file.json << {overwrite.name: overwrite.value}"
     * </pre>
     */
    String replaceableTarget;
    
    /**
     * <pre>
     * Represents the lookup key to replace.
     * it can be variable.name in case of variables,
     * or path of included file like /dir/included_file.json in case of includes.
     * </pre>
     */
    String replaceLookupKey;
    
    /**
     * Represents the overwrite json string like:
     * {overwrite.name: overwrite.value}
     */
    String overwriteJson;
}
