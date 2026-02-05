/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*    */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.retailModel.TerminalLiverpool;
/*    */ 
/*    */ 
/*    */ public class ValidateOptionalForceKeysOperationRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 15 */     (new ContextAssertions(context)).mandatory("terminalCode", String.class);
/*    */ 
/*    */     
/* 18 */     ITerminalDAO dao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*    */     
/* 20 */     String terminalCode = (String)context.get("terminalCode");
/* 21 */     String storeCode = (String)context.get("storeCode");
/* 22 */     TerminalLiverpool terminal = (TerminalLiverpool)dao.findByTerminalCodeAndStoreCode(terminalCode, storeCode);
/*    */     
/* 24 */     if (terminal != null && terminal.getNvram() != null && terminal.getNvram().getForceKeys() != null) {
/* 25 */       context.put("optionalForceKeys", terminal.getNvram().getForceKeys());
/*    */     } else {
/* 27 */       context.put("optionalForceKeys", Boolean.FALSE);
/*    */     } 
/* 29 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateOptionalForceKeysOperationRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */