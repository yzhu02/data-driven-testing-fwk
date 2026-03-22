package izh.services.ddt.extracted

/**
 * <pre>
 * Used as replaceable placeholder to be replaced by included content from specified file path.
 * Examples:
 * <code>"%include%=/testrr/rr_movie_ticket.json"</code>
 * <code>"%%include%=/testrr/rr_movie_ticket.json"</code>
 * <code>"%headersafe-include%=/testrr/rr_movie_ticket.json"</code>
 * <code>"%%headersafe-include%=/testrr/rr_movie_ticket.json"</code>
 * <code>"%testXXX-include%=/testrr/rr_movie_ticket.json"</code>
 * <code>"%%testXXX-include%=/testrr/rr_movie_ticket.json"</code>
 * </pre>
 * 
 * @author yzhu02
 *
 */
class InclReplaceableExpr extends ReplaceableExpr {
    
    /**
     * <pre>
     * The system built-in pre-include processor like 'headersafe' or test suite specific function name to process included content pre-include.
     * It's specified by putting on header of <code>include</code> directive. Examples as below:
     * <code>"%headersafe-include%=/testrr/rr_movie_ticket.json"</code>
     * <code>"%%headersafe-include%=/testrr/rr_movie_ticket.json"</code>
     * <code>"%testXXX-include%=/testrr/rr_movie_ticket.json"</code>
     * <code>"%%testXXX-include%=/testrr/rr_movie_ticket.json"</code>
     * If use built-in 'headersafe', the included content will replace '"' with '\"', '\n' with '' and '\r' with '' to be http header safe.
     * </pre>
     */
    String preInclude = false;
}
