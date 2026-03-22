package izh.services.ddt.extracted

/**
 * 
 * @author yzhu02
 *
 */
class FuncExpr {

    /**
     * <pre>
     * Represents complete function expression string.
     * Example: #createCart(${default_request_payload.CREATE_CART}) 
     * </pre>
     */
    String completeExpr;
    
    /**
     * <pre>
     * Represents extracted function name.
     * </pre>
     */
    String funcName;
    
    /**
     * Represents parameter expression string enclosed within (). It can be json string or ${variable.name}
     * 
     */
    String paramExpr
}
