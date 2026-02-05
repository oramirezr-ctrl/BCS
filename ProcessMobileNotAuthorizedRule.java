/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*    */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ import com.synthesis.bridge.bcore.i18n.Messages;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.configuration.TerminalConfigurationLvpl;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ import java.util.ArrayList;
/*    */ import java.util.Map;
/*    */ import org.apache.log4j.Logger;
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
/*    */ public class ProcessMobileNotAuthorizedRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 33 */   private Logger logger = Logger.getLogger(getClass());
/*    */   
/*    */   protected String doIt(Context context) {
/* 36 */     (new ContextAssertions(context)).optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B)
/* 37 */       .optional("terminalCode", String.class).optional("storeCode", String.class)
/* 38 */       .optional("cardPaymentResponseMap", Map.class);
/*    */     
/* 40 */     if (context.get("vtolStoreResponse") == null) {
/* 41 */       this.logger.debug("ProcessMobileNotAuthorizedRule-VTOL_STORE_RESPONSE null");
/* 42 */       return null;
/*    */     } 
/*    */     
/* 45 */     TerminalConfigurationLvpl terminalConfigurationLvpl = Util.getTerminalLiverpool(context, (ITerminalDAO)DaoFactory.create(ITerminalDAO.class));
/* 46 */     if (terminalConfigurationLvpl != null && terminalConfigurationLvpl.isNotAuthorizedTelephone()) {
/* 47 */       ArrayList resp = new ArrayList();
/*    */       
/* 49 */       Map responseMap = (Map)context.get("cardPaymentResponseMap");
/*    */       
/* 51 */       if (responseMap != null && !responseMap.isEmpty()) {
/* 52 */         Integer responseCode = (Integer)responseMap.get("responseCode");
/* 53 */         if (responseCode != null && responseCode.intValue() != 1) {
/* 54 */           resp.add(responseCode);
/* 55 */           String responseMessage = Messages.get("error.CICS_DIDNT_RECEIVE_MESSAGE");
/* 56 */           if (responseMap.get("responseMessage") != null && 
/* 57 */             !((String)responseMap.get("responseMessage")).equals("")) {
/* 58 */             responseMessage = (String)responseMap.get("responseMessage");
/*    */           }
/* 60 */           resp.add(responseMessage);
/*    */ 
/*    */           
/* 63 */           OperatorSession session = (OperatorSession)context.get("session");
/* 64 */           Util.cleanSerialized(session, false, false);
/* 65 */           throw BcBusinessExceptionFactory.create(11013, resp.toArray());
/*    */         } 
/*    */       } 
/*    */     } 
/* 69 */     return null;
/*    */   }
/*    */   
/*    */   static Class array$B;
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ProcessMobileNotAuthorizedRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */