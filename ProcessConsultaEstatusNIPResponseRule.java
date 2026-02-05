/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import ar.com.retailsolutions.common.util.Base64;
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*    */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ProcessConsultaEstatusNIPResponseRule
/*    */   extends ProcessMessageAbstractRule
/*    */ {
/*    */   static Class array$B;
/*    */   
/*    */   protected String doIt(Context context) {
/* 24 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/* 25 */       .optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B);
/*    */     
/* 27 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*    */     
/* 29 */     if (context.get("vtolStoreResponse") == null) {
/* 30 */       logger.debug("ProcessConsultaEstatusNIPResponseRule-VTOL_STORE_RESPONSE null");
/* 31 */       return null;
/*    */     } 
/*    */     
/* 34 */     byte[] response = (byte[])context.get("vtolStoreResponse");
/* 35 */     logger.debug("::ConsultaEstatusNIP:: response B64: " + Base64.encodeBytes(response));
/*    */ 
/*    */     
/* 38 */     int responseCode = (new Integer(getResponseCode(response))).intValue();
/*    */     
/* 40 */     String responseMessage = getResponseValue(response);
/*    */     
/* 42 */     String codeMessage = "";
/*    */     
/* 44 */     if (StringUtils.isNotEmpty(responseMessage)) {
/* 45 */       codeMessage = responseMessage.trim().substring(0, 2);
/* 46 */       codeMessage = codeMessage.trim();
/*    */     } 
/*    */     
/* 49 */     logger.debug("responseCode:" + responseCode + " - responseMessage" + responseMessage + " - codeMessage:" + codeMessage + "| - codeMessage.equals(02):" + codeMessage
/* 50 */         .equals("02") + "|");
/*    */     
/* 52 */     if (codeMessage.equals("01")) {
/* 53 */       context.put("isLpcSeteoCanales", Boolean.TRUE);
/* 54 */     } else if (codeMessage.equals("02")) {
/* 55 */       context.put("isdilisaWithNip", Boolean.TRUE);
/* 56 */     } else if (codeMessage.equals("00") || codeMessage
/* 57 */       .equals("03")) {
/*    */       
/* 59 */       boolean isMobileTerminal = false;
/*    */       
/* 61 */       ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*    */       
/* 63 */       if (Util.isMobileTerminal(context, terminalDao)) {
/* 64 */         isMobileTerminal = true;
/*    */       }
/*    */       
/* 67 */       boolean isKioscoTerminal = false;
/* 68 */       if (Util.isKioskoTerminal(context, terminalDao)) {
/* 69 */         isKioscoTerminal = true;
/*    */       }
/*    */       
/* 72 */       String cardType = (String)context.get("cardPaymentCardType");
/* 73 */       boolean isDilisaSuburbia = cardType.equals("dilisaSuburbia");
/*    */ 
/*    */       
/* 76 */       if (!isMobileTerminal && !isDilisaSuburbia && !isKioscoTerminal) {
/* 77 */         context.put("isNipSeted", Boolean.TRUE);
/*    */       } else {
/* 79 */         InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/* 80 */         inputDTO.setDilisaSinSeteoNIP(true);
/*    */       } 
/*    */     } 
/*    */ 
/*    */     
/* 85 */     context.put("codRespConsNip", codeMessage);
/*    */ 
/*    */     
/* 88 */     if (responseCode == 2) {
/* 89 */       throw BcBusinessExceptionFactory.create(11474);
/*    */     }
/*    */     
/* 92 */     boolean isDilisaWithNip = context.getBool("isdilisaWithNip", false);
/* 93 */     logger.debug("isDilisaWithNip:" + isDilisaWithNip);
/*    */     
/* 95 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessConsultaEstatusNIPResponseRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */