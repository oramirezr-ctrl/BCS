/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import ar.com.retailsolutions.common.util.Base64;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.CodiOperation;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.Warning;
/*     */ import java.util.ArrayList;
/*     */ import java.util.HashMap;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ProcessCODIResponseRule
/*     */   extends ProcessMessageAbstractRule
/*     */ {
/*     */   static Class array$B;
/*     */   
/*     */   protected String doIt(Context context) {
/*  33 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/*  34 */       .optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B)
/*  35 */       .optional("paymentAmount", DecimalNumber.class);
/*     */     
/*  37 */     if (context.get("vtolStoreResponse") == null) {
/*  38 */       logger.debug("ProcessOperationCODIResponseRule-VTOL_STORE_RESPONSE null");
/*  39 */       return null;
/*     */     } 
/*     */ 
/*     */     
/*  43 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */     
/*  45 */     context.put("isReintentoConfirmacionCodi", Boolean.FALSE);
/*     */ 
/*     */     
/*  48 */     byte[] response = (byte[])context.get("vtolStoreResponse");
/*     */     
/*  50 */     logger.debug("::DR:: response B64: " + Base64.encodeBytes(response));
/*     */ 
/*     */     
/*  53 */     int responseCode = (new Integer(getResponseCode(response))).intValue();
/*     */ 
/*     */     
/*  56 */     String responseMessage = getResponseValue(response);
/*     */     
/*  58 */     String tipoMensaje = getValue(response, 2, 1);
/*     */     
/*  60 */     logger.debug("tipoMensaje: " + tipoMensaje);
/*     */ 
/*     */     
/*  63 */     if (responseCode != 1 && responseCode != 9) {
/*  64 */       messageErrorResponse(ticket, response, responseMessage, (String)context.get("account"), context);
/*     */     }
/*     */ 
/*     */     
/*  68 */     if (StringUtils.isEmpty(responseMessage) && 
/*  69 */       responseCode == 9) {
/*  70 */       responseMessage = Messages.get("error.CICS_DIDNT_RECEIVE_MESSAGE");
/*     */     }
/*     */ 
/*     */     
/*  74 */     StoreLiverpoolOptions storeLiverpoolOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  75 */     logger.debug("responseCode:" + responseCode);
/*  76 */     if (responseCode == 9 || responseCode == 3 || responseCode == 7) {
/*     */ 
/*     */       
/*  79 */       boolean confirmationCodiPayment = (ticket != null && ticket.getCodiOperation() != null);
/*  80 */       logger.debug("confirmationCodiPayment:" + confirmationCodiPayment);
/*  81 */       if (!confirmationCodiPayment || (confirmationCodiPayment && responseCode != 3)) {
/*  82 */         throw BcBusinessExceptionFactory.create(51038, new String[] { responseMessage });
/*     */       }
/*     */       
/*  85 */       context.put("isReintentoConfirmacionCodi", Boolean.TRUE);
/*  86 */     } else if (responseCode == 1) {
/*     */       
/*  88 */       CodiOperation codiOperation = ticket.getCodiOperation();
/*     */       
/*  90 */       boolean isResponseConfirmacion = false;
/*     */ 
/*     */       
/*  93 */       String folioAntad = "";
/*  94 */       if (response.length >= 80) {
/*  95 */         folioAntad = getValue(response, 68, 12);
/*     */       } else {
/*  97 */         logger.debug("error folio antad la longitud response:" + response.length);
/*     */       } 
/*     */       
/* 100 */       logger.debug("folioAntad:" + folioAntad);
/*     */       
/* 102 */       if (codiOperation == null) {
/* 103 */         codiOperation = new CodiOperation();
/* 104 */         codiOperation.setFolioAntad(StringUtils.leftPad(folioAntad.trim(), 12, "0"));
/* 105 */         codiOperation.setPhoneNumber((String)context.get("phoneNumber"));
/*     */       } else {
/* 107 */         isResponseConfirmacion = true;
/*     */       } 
/*     */ 
/*     */ 
/*     */       
/* 112 */       String folioBanxico = "";
/* 113 */       if (response.length >= 100) {
/* 114 */         folioBanxico = getValue(response, 80, 20);
/*     */       }
/*     */       
/* 117 */       logger.debug("folioBanxico:" + folioBanxico);
/*     */       
/* 119 */       codiOperation.setFolioBanxico(folioBanxico);
/*     */ 
/*     */       
/* 122 */       String phoneNumber = (String)context.get("phoneNumber");
/* 123 */       if (StringUtils.isEmpty(phoneNumber) && ticket.getCodiOperation() == null) {
/*     */         
/* 125 */         String qr = "";
/* 126 */         if (response.length >= 500) {
/* 127 */           qr = getValue(response, 100, 500);
/*     */         }
/*     */         
/* 130 */         logger.debug("qr:" + qr);
/* 131 */         context.put("codiQRCode", qr);
/* 132 */         codiOperation.setCodiQRCode(qr);
/*     */       } 
/*     */ 
/*     */       
/* 136 */       if (isResponseConfirmacion) {
/* 137 */         Map responseMap = new HashMap();
/*     */         
/* 139 */         context.put("folioTransaccionCodi", codiOperation.getFolioAntad());
/* 140 */         context.put("folioBanxicoCodi", codiOperation.getFolioBanxico());
/* 141 */         context.put("authorizationCodeCodi", codiOperation.getFolioAntad());
/* 142 */         responseMap.put("authorizationCode", codiOperation.getFolioAntad());
/* 143 */         context.put("authorizationCode", codiOperation.getFolioAntad());
/* 144 */         responseMap.put("authorizationType", "ONLINE");
/* 145 */         context.put("cardPaymentResponseMap", responseMap);
/* 146 */         context.put("entryMethod", EntryMethodData.SCNR);
/* 147 */         InputMessageLiverpoolDTO inputDto = new InputMessageLiverpoolDTO();
/* 148 */         inputDto.setAccount(StringUtils.isNotEmpty(storeLiverpoolOptions.getCardNumberCODITlog()) ? storeLiverpoolOptions.getCardNumberCODITlog() : "0000000000000000");
/*     */         
/* 150 */         inputDto.setAutografa(true);
/* 151 */         context.put("cardPaymentResponseDto", inputDto);
/*     */ 
/*     */         
/* 154 */         List warningListFinish = new ArrayList();
/* 155 */         if (context.get("warningList") != null) {
/* 156 */           warningListFinish = (List)context.get("warningList");
/*     */         }
/* 158 */         Warning warningFinish = new Warning();
/* 159 */         warningFinish.setMessage(Messages.get("warning.codi.payment.confirmation.message"));
/* 160 */         warningListFinish.add(warningFinish);
/* 161 */         context.put("warningList", warningListFinish);
/*     */       } else {
/* 163 */         ticket.setCodiOperation(codiOperation);
/* 164 */         OperatorSession operatorSession = (OperatorSession)context.get("session");
/* 165 */         operatorSession.getSerializedTransaction().setTransaction((Transaction)ticket);
/*     */       } 
/*     */ 
/*     */       
/* 169 */       OperatorSession session = (OperatorSession)context.get("session");
/* 170 */       session.getSerializedTransaction().setTransaction((Transaction)ticket);
/* 171 */       context.put("transaction", ticket);
/*     */     
/*     */     }
/*     */     else {
/*     */       
/* 176 */       throw BcBusinessExceptionFactory.create(51038, new String[] { responseMessage });
/*     */     } 
/*     */ 
/*     */     
/* 180 */     logger.debug("Fin rule ContextKeysLiverpool.IS_REINTENTO_CONFIRMACION_CODI:" + context
/* 181 */         .get("isReintentoConfirmacionCodi"));
/* 182 */     return null;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessCODIResponseRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */