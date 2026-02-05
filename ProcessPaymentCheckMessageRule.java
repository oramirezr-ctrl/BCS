/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import ar.com.retailsolutions.common.util.Base64;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.Warning;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ProcessPaymentCheckMessageRule
/*     */   extends ProcessMessageAbstractRule
/*     */ {
/*     */   static Class array$B;
/*     */   
/*     */   protected String doIt(Context context) {
/*  29 */     (new ContextAssertions(context)).optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B)
/*  30 */       .mandatory("transaction", TicketLiverpool.class);
/*     */     
/*  32 */     if (context.get("vtolStoreResponse") == null) {
/*  33 */       logger.debug("ProcessPaymentCheckMessageRule-VTOL_STORE_RESPONSE null");
/*  34 */       return null;
/*     */     } 
/*     */     
/*  37 */     String authorizationType = null;
/*  38 */     String authorization = null;
/*     */ 
/*     */     
/*  41 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */ 
/*     */     
/*  44 */     byte[] response = (byte[])context.get("vtolStoreResponse");
/*  45 */     logger.debug("::JC:: response Check B64: " + Base64.encodeBytes(response));
/*     */     
/*  47 */     int responseCode = getResponseCode(response);
/*     */ 
/*     */     
/*  50 */     String responseMessage = getResponseValue(response);
/*     */     
/*  52 */     if (responseCode != 1 && responseCode != 9 && responseCode != 4 && responseCode != 7)
/*     */     {
/*  54 */       if (ticket != null) {
/*  55 */         ProcessMessageAbstractRule.messageErrorResponse(ticket, response, responseMessage, null, context);
/*     */       }
/*     */     }
/*     */     
/*  59 */     List warningListError = null;
/*     */     
/*  61 */     if (responseCode == 2) {
/*  62 */       throw BcBusinessExceptionFactory.create(51038, new String[] { responseMessage });
/*     */     }
/*  64 */     if (responseCode == 1) {
/*  65 */       authorizationType = "ONLINE";
/*     */       
/*  67 */       authorization = getAuthorizationCode(response).replaceFirst("^0*", "");
/*     */     } else {
/*  69 */       if (responseMessage == null || responseMessage.trim().equals("")) {
/*  70 */         responseMessage = Messages.get("error.CICS_DIDNT_RECEIVE_MESSAGE");
/*     */       }
/*     */       
/*  73 */       warningListError = new ArrayList();
/*     */       
/*  75 */       if (context.get("warningList") != null) {
/*  76 */         warningListError = (List)context.get("warningList");
/*     */       }
/*  78 */       Warning warning = new Warning();
/*  79 */       warning.setMessage(responseMessage);
/*  80 */       warningListError.add(warning);
/*  81 */       context.put("warningList", warningListError);
/*  82 */       authorizationType = "APROBACION TELEFONICA";
/*     */     } 
/*     */     
/*  85 */     if (getStringPackedResponseValue(response, 14, 1).equals("10")) {
/*  86 */       context.put("checkSupportPrint", "10");
/*     */     } else {
/*  88 */       context.put("checkSupportPrint", "00");
/*     */       
/*  90 */       String solicitafranquear = (String)context.get("checkTypeOfWriting");
/*  91 */       if ("10".equalsIgnoreCase(solicitafranquear)) {
/*  92 */         List warningList = new ArrayList();
/*  93 */         if (context.get("warningList") != null) {
/*  94 */           warningList = (List)context.get("warningList");
/*     */         }
/*  96 */         Warning warning = new Warning();
/*  97 */         warning.setMessage(Messages.get("warning.used.check"));
/*  98 */         warningList.add(warning);
/*  99 */         context.put("warningList", warningList);
/*     */       } 
/*     */     } 
/*     */     
/* 103 */     if (authorization != null) {
/* 104 */       context.put("checkAuthorizationCode", StringUtils.leftPad(authorization, 8, "0"));
/* 105 */     } else if (responseCode == 9 || responseCode == 4 || responseCode == 7) {
/*     */       
/* 107 */       validateAuthorizationCode(context, warningListError);
/*     */     } 
/*     */     
/* 110 */     context.put("authorizationType", authorizationType);
/*     */     
/* 112 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void validateAuthorizationCode(Context context, List warningList) {
/* 121 */     OperatorSession session = (OperatorSession)context.get("session");
/*     */     
/*     */     try {
/* 124 */       (new ContextAssertions(context)).mandatory("cardAuthorizationCode", String.class);
/* 125 */     } catch (Exception e) {
/* 126 */       FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("authorizationCodeCheck", "alphanumeric", "cardAuthorizationCode", "labelTitleAuthorizationCodeCheck");
/*     */       
/* 128 */       if (warningList != null) {
/* 129 */         fieldRequest.putAdditionalInformation("warningList", warningList);
/*     */       }
/* 131 */       session.addFieldRequest((FieldRequest)fieldRequest);
/* 132 */       throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessPaymentCheckMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */