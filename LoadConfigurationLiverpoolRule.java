/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.configuration;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.business.rules.configuration.LoadConfigurationRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*    */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*    */ import com.synthesis.bridge.bcore.daos.ITerminalStateRemoteDAO;
/*    */ import com.synthesis.bridge.bcore.entities.TerminalState;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ import java.util.Iterator;
/*    */ import java.util.Map;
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
/*    */ 
/*    */ 
/*    */ public class LoadConfigurationLiverpoolRule
/*    */   extends LoadConfigurationRule
/*    */ {
/*    */   public String doIt(Context context) {
/* 41 */     (new ContextAssertions(context)).mandatory("terminalCode", String.class);
/* 42 */     super.doIt(context);
/* 43 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/* 44 */     if (Util.isKioskoTerminal(context, terminalDao)) {
/* 45 */       String terminalId = context.getString("terminalCode");
/*    */       
/* 47 */       ITerminalStateRemoteDAO terminalStateRemoteDAO = (ITerminalStateRemoteDAO)DaoFactory.create(ITerminalStateRemoteDAO.class);
/* 48 */       TerminalState terminalState = terminalStateRemoteDAO.getTerminalStatusById(Integer.valueOf(terminalId));
/*    */       
/* 50 */       String connectionId = context.getString("connectionId");
/* 51 */       if (terminalState != null) {
/* 52 */         Iterator it = terminalState.getMultiStoresList().entrySet().iterator();
/* 53 */         while (it.hasNext()) {
/* 54 */           Map.Entry entry = it.next();
/* 55 */           String connectId = entry.getValue().toString();
/* 56 */           if (connectId.equals(connectionId)) {
/* 57 */             context.put("multiStoreCode", entry.getKey().toString());
/*    */             
/*    */             break;
/*    */           } 
/*    */         } 
/*    */       } 
/*    */     } 
/* 64 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\configuration\LoadConfigurationLiverpoolRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */