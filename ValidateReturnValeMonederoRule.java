/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.monedero;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*    */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ 
/*    */ public class ValidateReturnValeMonederoRule
/*    */   extends BusinessAbstractRule {
/*    */   protected String doIt(Context context) {
/* 12 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/* 13 */     boolean isterminalWeb = Util.isWebTerminal(context, terminalDao);
/*    */     
/* 15 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\monedero\ValidateReturnValeMonederoRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */