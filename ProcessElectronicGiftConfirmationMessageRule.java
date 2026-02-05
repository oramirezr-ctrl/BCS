/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.core.exceptions.BcException;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.representations.WarningData;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.IGiftPlanEventDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.GiftPlanType;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ public class ProcessElectronicGiftConfirmationMessageRule
/*     */   extends ProcessMessageAbstractRule
/*     */ {
/*     */   static Class array$B;
/*     */   
/*     */   protected String doIt(Context context) {
/*  34 */     (new ContextAssertions(context)).optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B)
/*  35 */       .mandatory("transaction", TicketLiverpool.class);
/*     */     
/*  37 */     if (context.get("vtolStoreResponse") == null) {
/*  38 */       logger.debug("ProcessElectronicGiftConfirmationMessageRule-VTOL_STORE_RESPONSE null");
/*  39 */       return null;
/*     */     } 
/*     */     
/*  42 */     IGiftPlanEventDAO giftPlanDao = (IGiftPlanEventDAO)DaoFactory.create(IGiftPlanEventDAO.class);
/*     */ 
/*     */     
/*  45 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */     
/*  47 */     boolean isCDI = false;
/*  48 */     if (ticket != null) {
/*  49 */       isCDI = ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_CENTRO_DISENO_INTERIORES);
/*     */     }
/*     */ 
/*     */     
/*  53 */     byte[] response = (byte[])context.get("vtolStoreResponse");
/*     */ 
/*     */     
/*  56 */     int responseCode = getResponseCode(response);
/*     */ 
/*     */     
/*  59 */     String responseMessage = getResponseValue(response);
/*     */     
/*  61 */     if (responseCode != 1 && responseCode != 9 && 
/*  62 */       ticket != null) {
/*  63 */       String account = "";
/*  64 */       if (ticket.getSomsOrder() != null && ticket.getSomsOrder().getSomsAccountNumber() != null) {
/*  65 */         account = ticket.getSomsOrder().getSomsAccountNumber();
/*  66 */       } else if (ticket.getGiftsPlan() != null && ticket.getGiftsPlan().getGiftsPlanReference() != null) {
/*  67 */         account = ticket.getGiftsPlan().getGiftsPlanReference().toString();
/*     */       } 
/*  69 */       ProcessMessageAbstractRule.messageErrorResponse(ticket, response, responseMessage, account, context);
/*     */     } 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*  78 */     boolean ingresoItem = (context.getBool("isFirstTransaction", false) || (!context.getBool("isFirstTransaction", false) && !context.getBool("isFinishTransaction", false)));
/*     */     
/*  80 */     if (ingresoItem && responseCode != 1) {
/*  81 */       throw new BcException(responseMessage, 51038);
/*     */     }
/*     */     
/*  84 */     if (responseCode == 1) {
/*     */       
/*  86 */       if (response.length >= 104) {
/*     */         
/*  88 */         String beneficiaryState1 = getResponseValueforString(response, 180, 10);
/*  89 */         String beneficiaryState2 = getResponseValueforString(response, 190, 10);
/*     */         
/*  91 */         String beneficiaryName1 = getResponseValueforString(response, 104, 38);
/*  92 */         String beneficiaryName2 = getResponseValueforString(response, 142, 38);
/*     */         
/*  94 */         String beneficiaryDelegation1 = getResponseValueforString(response, 67, 15);
/*  95 */         String beneficiaryDelegation2 = getResponseValueforString(response, 82, 15);
/*     */         
/*  97 */         int eventType = getPackedResponseValue(response, 98, 2);
/*  98 */         ticket.setEventType(new Integer(eventType));
/*     */         
/* 100 */         GiftPlanType gpt = giftPlanDao.getGiftPlanTypeByEventType(eventType + "");
/* 101 */         if (ticket.getGiftsPlan() != null && gpt != null) {
/* 102 */           ticket.getGiftsPlan().setTypeEvent(new Integer(eventType));
/* 103 */           ticket.getGiftsPlan().setTypeEventString(gpt.getEventDescription());
/*     */         } 
/*     */ 
/*     */         
/* 107 */         if (ticket.getGiftsPlan() != null && ticket.getGiftsPlan().getGiftsPlanReference() != null) {
/* 108 */           ticket.getGiftsPlan().setBeneficiaryName1(beneficiaryName1);
/* 109 */           ticket.getGiftsPlan().setBeneficiaryName2(beneficiaryName2);
/* 110 */           ticket.getGiftsPlan().setBeneficiaryDelegation1(beneficiaryDelegation1);
/* 111 */           ticket.getGiftsPlan().setBeneficiaryDelegation2(beneficiaryDelegation2);
/* 112 */           ticket.getGiftsPlan().setBeneficiaryState1(beneficiaryState1);
/* 113 */           ticket.getGiftsPlan().setBeneficiaryState2(beneficiaryState2);
/*     */         } 
/*     */       } 
/*     */       
/* 117 */       if (ingresoItem) {
/* 118 */         this; String monederoElectronico = getStringPackedResponseValue(response, 14, 12);
/* 119 */         monederoElectronico = StringUtils.right(monederoElectronico, 13);
/* 120 */         ticket.setMonederoRegaloElectronico(monederoElectronico);
/* 121 */         context.put("montoMonedero", monederoElectronico);
/* 122 */         int typeRE = -1;
/* 123 */         if (ticket.getGiftsPlan() != null) {
/* 124 */           typeRE = ticket.getGiftsPlan().getTipoRegaloElectronico();
/*     */         }
/* 126 */         if (typeRE == 2 || typeRE == 4 || typeRE == 3)
/*     */         {
/*     */           
/* 129 */           getAdditionalData(response, context, typeRE, new Double(((DecimalNumber)context
/* 130 */                 .get("itemQty")).toString()));
/*     */         }
/*     */       } 
/*     */     } else {
/* 134 */       if (responseCode == 2) {
/* 135 */         StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/* 136 */         if (storeOptions != null && !storeOptions.isEnabledMesaRegaloMES() && !StringUtils.left(responseMessage, 2).equals("18")) {
/* 137 */           ticket.getGiftsPlan().setGiftsPlanReference(null);
/*     */         }
/*     */         
/* 140 */         if (!StringUtils.left(responseMessage, 2).equals("18")) {
/* 141 */           storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/* 142 */           boolean isEnabledMesaRegaloMES = (storeOptions != null && storeOptions.isEnabledMesaRegaloMES());
/* 143 */           if (!isEnabledMesaRegaloMES) {
/* 144 */             ticket.getGiftsPlan().setGiftsPlanReference(null);
/*     */           }
/*     */         } 
/*     */         
/* 148 */         if (StringUtils.left(responseMessage, 2).equals("02")) {
/* 149 */           OperatorSession operatorSession = (OperatorSession)context.get("session");
/* 150 */           FieldLiverpoolRequest fieldRequest = Util.getFieldLiverpoolRequestCDI();
/* 151 */           List warningListError = new ArrayList();
/* 152 */           WarningData warning = new WarningData();
/* 153 */           warning.setMessage(responseMessage);
/* 154 */           warningListError.add(warning);
/* 155 */           fieldRequest.putAdditionalInformation("displayErrorMessage", warningListError);
/* 156 */           operatorSession.addFieldRequest((FieldRequest)fieldRequest);
/* 157 */           throw new BcAdditionalDataRequiredException(operatorSession.getFieldRequests());
/* 158 */         }  if (isCDI) {
/* 159 */           String logMessage = "Transaccion rechazada: " + responseMessage;
/* 160 */           throw new BcException(logMessage, 51038);
/* 161 */         }  if (StringUtils.left(responseMessage, 2).equals("18"))
/*     */         {
/* 163 */           throw new BcException(responseMessage, 11422);
/*     */         }
/* 165 */         throw new BcException(responseMessage, 51038);
/*     */       } 
/* 167 */       if (responseCode == 9 || responseCode == 7 || responseCode == 4) {
/*     */ 
/*     */         
/* 170 */         if (StringUtils.isEmpty(responseMessage)) {
/* 171 */           responseMessage = Messages.get("error.DIDNT_RECIEVE_MESSAGE");
/*     */         }
/* 173 */         throw BcBusinessExceptionFactory.create(51038, new Object[] { responseMessage });
/*     */       } 
/*     */     } 
/* 176 */     ticket.setProcessMsgCDI(true);
/* 177 */     OperatorSession session = (OperatorSession)context.get("session");
/* 178 */     if (session.getSerializedTransaction() != null) {
/* 179 */       session.getSerializedTransaction().setTransaction((Transaction)ticket);
/*     */     }
/* 181 */     context.put("transaction", ticket);
/*     */     
/* 183 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   private String getResponseValueforString(byte[] response, int posicion, int tamanio) {
/* 188 */     if (response.length < posicion + tamanio)
/* 189 */       return ""; 
/* 190 */     byte[] responseValue = new byte[tamanio];
/* 191 */     System.arraycopy(response, posicion, responseValue, 0, tamanio);
/* 192 */     return Util.removeInvalidCharacter(new String(responseValue));
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void getAdditionalData(byte[] response, Context context, int tipoRegaloElectronico, Double qty) throws BcException {
/* 199 */     String itemCode = (String)context.get("itemBarcode");
/* 200 */     if (itemCode != null) {
/* 201 */       context.put("itemCode", itemCode);
/*     */     }
/*     */     
/* 204 */     if (response.length >= 98) {
/* 205 */       String description = getValue(response, 87, 18);
/* 206 */       context.put("itemDescription", description);
/*     */     } 
/*     */     
/* 209 */     if (qty == null) {
/* 210 */       qty = new Double(1.0D);
/*     */     }
/* 212 */     double qtyOriginal = 0.0D;
/*     */     
/* 214 */     if (response.length >= 75) {
/* 215 */       qtyOriginal = getPackedResponseValue(response, 73, 2);
/* 216 */       int qtyResponse = (int)(qtyOriginal / 100.0D);
/* 217 */       if (qty.intValue() > qtyResponse) {
/* 218 */         throw BcBusinessExceptionFactory.create(11133)
/* 219 */           .arg(qtyResponse + "");
/*     */       }
/* 221 */       qtyOriginal /= 100.0D;
/* 222 */       context.put("itemQty", new DecimalNumber(qtyOriginal));
/*     */     } 
/*     */     
/* 225 */     DecimalNumber priceDecimal = (DecimalNumber)context.get("itemPrice");
/* 226 */     if (response.length >= 73 && (
/* 227 */       tipoRegaloElectronico == 2 || tipoRegaloElectronico == 4)) {
/*     */       
/* 229 */       this; String price = getStringPackedResponseValue(response, 67, 6);
/* 230 */       priceDecimal = (new DecimalNumber(price)).newScale(2);
/* 231 */       priceDecimal = priceDecimal.div(DecimalNumber.HUNDRED).newScale(2);
/* 232 */       context.put("itemPrice", priceDecimal);
/*     */     } 
/*     */     
/* 235 */     if (priceDecimal == null || qtyOriginal == 0.0D)
/* 236 */       throw BcBusinessExceptionFactory.create(11017); 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessElectronicGiftConfirmationMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */