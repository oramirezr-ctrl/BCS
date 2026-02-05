/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.configuration;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*    */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.retailModel.TerminalLiverpool;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ConfigureTerminalRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 25 */     (new ContextAssertions(context)).mandatory("terminalCode", String.class)
/* 26 */       .mandatory("storeCode", String.class)
/* 27 */       .mandatory("enablingTerminal", Boolean.class);
/*    */     
/* 29 */     String terminalCode = (String)context.get("terminalCode");
/* 30 */     String storeCode = (String)context.get("storeCode");
/* 31 */     Boolean enabling = (Boolean)context.get("enablingTerminal");
/*    */     
/* 33 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*    */     
/* 35 */     TerminalLiverpool terminal = (TerminalLiverpool)terminalDao.findByTerminalCodeAndStoreCode(terminalCode, storeCode);
/*    */ 
/*    */     
/* 38 */     if (terminal == null) {
/* 39 */       throw BcBusinessExceptionFactory.create(10412);
/*    */     }
/* 41 */     if (enabling.booleanValue()) {
/* 42 */       if (terminal.getNvram() != null && terminal.getNvram().getTerminalTaken() != null && terminal
/* 43 */         .getNvram().getTerminalTaken().booleanValue()) {
/* 44 */         throw BcBusinessExceptionFactory.create(51212);
/*    */       }
/* 46 */       terminal.getNvram().setTerminalTaken(Boolean.TRUE);
/*    */     } else {
/*    */       
/* 49 */       terminal.getNvram().setTerminalTaken(Boolean.FALSE);
/*    */     } 
/* 51 */     terminalDao.update(terminal);
/* 52 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\configuration\ConfigureTerminalRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */