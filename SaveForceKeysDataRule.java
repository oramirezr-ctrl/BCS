/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments.card;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*    */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.retailModel.TerminalLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import org.slf4j.Logger;
/*    */ import org.slf4j.LoggerFactory;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class SaveForceKeysDataRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 18 */   private static final Logger logger = LoggerFactory.getLogger(SaveForceKeysDataRule.class);
/*    */ 
/*    */   
/*    */   protected String doIt(Context context) {
/* 22 */     boolean forceKeys = context.getBool("forceKeys", false);
/*    */     
/* 24 */     if (forceKeys) {
/* 25 */       TerminalLiverpool terminal = (TerminalLiverpool)context.get("terminal");
/* 26 */       if (terminal != null) {
/* 27 */         ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/* 28 */         if (terminal.getNvram() != null)
/* 29 */           terminal.getNvram().setForceKeys(Boolean.TRUE); 
/* 30 */         terminalDao.update(terminal);
/*    */       } else {
/* 32 */         logger.debug("SaveForceKeysDataRule: No se puede actualizar terminal");
/*    */       } 
/*    */     } 
/*    */ 
/*    */     
/* 37 */     InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/* 38 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/* 39 */     if (inputDTO != null && ticket != null) {
/* 40 */       ticket.setForceKeysInjection(inputDTO.isForceKeysInjection());
/*    */     }
/* 42 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\card\SaveForceKeysDataRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */