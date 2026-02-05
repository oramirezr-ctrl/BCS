/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.entities.StoreOptions;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.exception.BcBusinessExceptionLiverpoolFactory;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.exception.BcBusinessLiverpoolException;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.PinpadUtil;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.ICustomerStatusDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.IFloorLimitDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.IIncidentReportEwalletDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.MessageDilisaNip;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.Warning;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import com.synthesis.fwk.util.encode.Base64;
/*     */ import java.io.UnsupportedEncodingException;
/*     */ import java.util.ArrayList;
/*     */ import java.util.HashMap;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ProcessDILISAResponseRule
/*     */   extends ProcessMessageAbstractRule
/*     */ {
/*  55 */   public static final Logger logger = Logger.getLogger(ProcessDILISAResponseRule.class);
/*     */   
/*     */   protected String doIt(Context ctx) {
/*  58 */     (new ContextAssertions(ctx)).optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B)
/*  59 */       .mandatory("storeOptions", StoreOptions.class)
/*  60 */       .mandatory("transaction", TicketLiverpool.class)
/*  61 */       .mandatory("session", OperatorSession.class);
/*     */     
/*  63 */     if (ctx.get("vtolStoreResponse") == null) {
/*  64 */       logger.debug("ProcessDILISAResponseRule-VTOL_STORE_RESPONSE null");
/*  65 */       return null;
/*     */     } 
/*     */     
/*  68 */     TicketLiverpool ticket = (TicketLiverpool)ctx.get("transaction");
/*     */ 
/*     */     
/*  71 */     byte[] response = (byte[])ctx.get("vtolStoreResponse");
/*     */     
/*  73 */     if (response != null) {
/*  74 */       logger.debug("response B64: " + Base64.encodeBytes(response));
/*     */     } else {
/*  76 */       logger.debug("response B64: is NULL");
/*     */     } 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*  83 */     DecimalNumber amount = (DecimalNumber)ctx.get("paymentAmount");
/*     */     
/*  85 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)ctx.get("storeOptions");
/*     */     
/*  87 */     String account = null;
/*     */     
/*  89 */     if ((!ticket.getType().is(TransactionSubtype.PAYMENT_ON_ACCOUNT) || ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SERVICES_PAYMENT_AND_EXTERNAL_CARDS)) && 
/*  90 */       !ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.PROMASS_PAYMENT_SEGMENT_CARD) && 
/*  91 */       !ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.PROMASS_PAYMENT_TOTAL_CARD) && 
/*  92 */       !ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.RETURN_LIVERPOOL_XTEND)) {
/*     */       try {
/*  94 */         (new ContextAssertions(ctx)).mandatory("cardPaymentResponseDto", InputMessageLiverpoolDTO.class);
/*     */ 
/*     */         
/*  97 */         InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)ctx.get("cardPaymentResponseDto");
/*  98 */         account = inputDto.getAccount();
/*  99 */       } catch (Exception e) {
/* 100 */         OperatorSession session = (OperatorSession)ctx.get("session");
/* 101 */         FieldRequest fieldRequest = new FieldRequest("cardPaymentResponseDto", "dataType");
/*     */         
/* 103 */         session.addFieldRequest(fieldRequest);
/* 104 */         throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */       }
/*     */     
/* 107 */     } else if (ticket.getAccountPayment() != null) {
/* 108 */       if (ticket.getAccountPayment().getAccount() != null) {
/* 109 */         account = ticket.getAccountPayment().getAccount();
/*     */       }
/* 111 */       if (ticket.getAccountPayment().getAmount() != null) {
/* 112 */         amount = ticket.getAccountPayment().getAmount();
/*     */       }
/*     */     } else {
/* 115 */       throw BcBusinessExceptionFactory.create(11156);
/*     */     } 
/*     */ 
/*     */     
/* 119 */     ICustomerStatusDAO customerStatusDao = (ICustomerStatusDAO)DaoFactory.create(ICustomerStatusDAO.class);
/*     */     
/* 121 */     IFloorLimitDAO floorLimitDao = (IFloorLimitDAO)DaoFactory.create(IFloorLimitDAO.class);
/*     */     
/* 123 */     boolean reverse = false;
/*     */ 
/*     */     
/* 126 */     String authorizationCode = null;
/* 127 */     String authorizationType = null;
/*     */     
/* 129 */     Map responseMap = new HashMap();
/*     */ 
/*     */     
/* 132 */     int responseCode = ProcessMessageAbstractRule.getResponseCode(response);
/*     */     
/* 134 */     if (ctx.getBool("isEWallet", false) && responseCode == 1) {
/*     */       
/* 136 */       String accountOriginal = getStringPackedResponseValue(response, 14, 12);
/* 137 */       logger.debug("ProcessDILISAResponseRule-accountOriginal:" + accountOriginal);
/*     */       
/* 139 */       if (account != null) {
/* 140 */         String valuePrefix = account.substring(0, 6);
/* 141 */         int indexIni = accountOriginal.indexOf(valuePrefix);
/* 142 */         if (indexIni > 0) {
/* 143 */           accountOriginal = accountOriginal.substring(indexIni, indexIni + 16);
/*     */         } else {
/* 145 */           logger.debug("no se encontro el prefijo:" + valuePrefix + "[" + account + "]");
/* 146 */           accountOriginal = accountOriginal.substring(0, 16);
/*     */         } 
/*     */       } 
/*     */       
/* 150 */       account = accountOriginal;
/* 151 */       ctx.put("account", accountOriginal);
/* 152 */       ctx.put("idTokenEWallet", accountOriginal);
/* 153 */       if (ticket.getAccountPayment() != null) {
/* 154 */         ticket.getAccountPayment().setAccount(accountOriginal);
/*     */       }
/*     */     } 
/*     */     
/* 158 */     String responseMessage = ProcessMessageAbstractRule.getResponseValue(response);
/*     */ 
/*     */     
/* 161 */     if (ctx.getBool("isEWallet", false)) {
/* 162 */       ctx.put("responseMessage", responseMessage);
/* 163 */       Util.saveResponsePocket(ctx, responseCode);
/* 164 */       Util.saveRecordPocket(ctx, (IIncidentReportEwalletDAO)DaoFactory.create(IIncidentReportEwalletDAO.class));
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 169 */     if (responseCode != 1 && responseCode != 9 && 
/* 170 */       account != null) {
/* 171 */       ProcessMessageAbstractRule.messageErrorResponse(ticket, response, responseMessage, account, ctx);
/*     */     }
/*     */     
/* 174 */     if (responseMessage == null || responseMessage.trim().length() == 0) {
/* 175 */       if (responseCode == 9) {
/* 176 */         responseMessage = Messages.get("error.CICS_DIDNT_RECEIVE_MESSAGE");
/*     */       }
/*     */ 
/*     */       
/* 180 */       if (responseCode == 2 && response[8] == 17) {
/* 181 */         responseMessage = Messages.get("error.CICS_REJECT_PAYMENT");
/*     */       }
/*     */     } 
/*     */     
/* 185 */     String cardType = (String)ctx.get("cardPaymentCardType");
/*     */ 
/*     */     
/* 188 */     boolean isLPC = (cardType != null && (cardType.equals("bancariaPropia") || cardType.equals("bancariaPropiaSuburbia")));
/*     */     
/* 190 */     if (storeOptions.isDilisaNip()) {
/*     */       try {
/* 192 */         byte[] tagsRepsonse = getPinpadTag(response, new Integer(0), isLPC);
/* 193 */         responseMap.put("PINPAD_RESPONSE_EMV_TAGS", 
/* 194 */             Base64.encodeBytes(tagsRepsonse));
/* 195 */         logger.debug("response hex:" + PinpadUtil.getAscToHex(response));
/* 196 */         logger.debug("tagsRepsonse:" + PinpadUtil.getAscToHex(tagsRepsonse));
/* 197 */       } catch (UnsupportedEncodingException e) {
/* 198 */         logger.error("Error:" + e, e);
/* 199 */       } catch (Exception e) {
/* 200 */         logger.error("Error:" + e, e);
/*     */       } 
/*     */     }
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 207 */     boolean rechazaEwallet = (ctx.getBool("isEWallet", false) && ticket.getType() != null && (ticket.getType().is(TransactionSubtype.SALE) || ticket.getType().equals(TransactionSubtype.PAYMENT_ON_ACCOUNT) || ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.PROMASS_PAYMENT_SEGMENT_CARD) || ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.PROMASS_PAYMENT_TOTAL_CARD)) && (responseCode == 2 || responseCode == 9 || responseCode == 4 || responseCode == 7));
/*     */ 
/*     */ 
/*     */     
/* 211 */     if (responseCode == 2 || rechazaEwallet) {
/* 212 */       if (ticket.getType().is(TransactionSubtype.PAYMENT_ON_ACCOUNT)) {
/* 213 */         List warningListTest = new ArrayList();
/* 214 */         if (ctx.get("warningList") != null) {
/* 215 */           warningListTest = (List)ctx.get("warningList");
/*     */         }
/* 217 */         Warning warningTest = new Warning();
/* 218 */         warningTest.setMessage(Messages.get("error.DILISA_NOT_FOUND"));
/* 219 */         warningListTest.add(warningTest);
/* 220 */         ctx.put("warningList", warningListTest);
/*     */       } 
/*     */       
/* 223 */       if (storeOptions != null && storeOptions.isDilisaNip()) {
/* 224 */         String messageOperator = responseMessage;
/* 225 */         logger.debug("responseMessage:" + responseMessage);
/* 226 */         List messagesDilisaNip = storeOptions.getMessagesDilisaNip();
/* 227 */         if (messagesDilisaNip != null && messagesDilisaNip.size() > 0) {
/* 228 */           for (int i = 0; i < messagesDilisaNip.size(); i++) {
/* 229 */             MessageDilisaNip messageDilisaNip = messagesDilisaNip.get(i);
/* 230 */             logger.debug("Si empiezo con:" + messageDilisaNip.getMsgResponse().toUpperCase());
/* 231 */             if (messageDilisaNip.getMsgResponse() != null && responseMessage
/* 232 */               .toUpperCase().startsWith(messageDilisaNip.getMsgResponse().toUpperCase())) {
/* 233 */               messageOperator = messageDilisaNip.getMsgOperator();
/*     */             }
/*     */           } 
/*     */         }
/*     */         
/* 238 */         ArrayList resp = new ArrayList();
/* 239 */         resp.add(new Integer(11013));
/* 240 */         resp.add(messageOperator);
/*     */         
/* 242 */         String token = (String)responseMap.get("PINPAD_RESPONSE_EMV_TAGS");
/*     */         
/* 244 */         ITerminalDAO terminalDAO = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*     */         
/* 246 */         if (rechazaEwallet || (isLPC && storeOptions.isDilisaNip() && token != null && !Util.isMobileTerminal(ctx, terminalDAO) && 
/* 247 */           !Util.isWebTerminal(ctx, terminalDAO))) {
/*     */           
/* 249 */           BcBusinessLiverpoolException bcBusinessException = (BcBusinessLiverpoolException)BcBusinessExceptionLiverpoolFactory.create(11013, resp.toArray());
/* 250 */           bcBusinessException.putAdditionalInformation("PINPAD_RESPONSE_EMV_TAGS", token);
/* 251 */           throw bcBusinessException;
/*     */         } 
/*     */         
/* 254 */         throw BcBusinessExceptionFactory.create(11013, resp.toArray());
/*     */       } 
/*     */ 
/*     */       
/* 258 */       throw BcBusinessExceptionFactory.create(51038, new String[] { responseMessage });
/*     */     } 
/*     */ 
/*     */     
/* 262 */     boolean isSaleTransaction = ticket.getType().is(TransactionSubtype.SALE);
/*     */     
/* 264 */     boolean isRefundTransaction = (ticket.getType().is(TransactionSubtype.RETURN) || ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.RETURN_LIVERPOOL_XTEND));
/*     */     
/* 266 */     if (responseCode == 9 || responseCode == 4 || responseCode == 7) {
/*     */ 
/*     */ 
/*     */ 
/*     */       
/* 271 */       if (isRefundTransaction) {
/* 272 */         if (responseCode == 9 || (responseCode == 4 && 
/* 273 */           StringUtils.isNotEmpty(responseMessage) && responseMessage
/* 274 */           .startsWith("28"))) {
/* 275 */           responseCode = 1;
/* 276 */           reverse = true;
/* 277 */           authorizationCode = StringUtils.leftPad(ticket.getUserName(), 8, "0");
/*     */         } 
/* 279 */       } else if (responseCode == 4 || responseCode == 9) {
/* 280 */         reverse = true;
/*     */       } 
/*     */       
/* 283 */       if (isSaleTransaction && (responseCode != 1 || responseMessage
/* 284 */         .startsWith("28")))
/*     */       {
/*     */ 
/*     */ 
/*     */ 
/*     */         
/* 290 */         if (account != null) {
/* 291 */           String accountToSearch = account;
/* 292 */           if (!account.startsWith("601431") && account.length() == 16) {
/* 293 */             accountToSearch = accountToSearch.substring(0, 14);
/*     */           }
/*     */ 
/*     */ 
/*     */           
/* 298 */           Integer acc = null;
/* 299 */           byte tender = ConstantsLiverpoolModel.TenderConstants.DILISA_TENDER_GSA.byteValue();
/*     */           try {
/* 301 */             acc = customerStatusDao.getCustomerAccountStatus(tender, accountToSearch);
/* 302 */           } catch (RuntimeException runtimeException) {}
/*     */ 
/*     */           
/* 305 */           if (acc != null) {
/* 306 */             int accountStatus = acc.intValue();
/*     */             
/*     */             try {
/* 309 */               int floorLimit = floorLimitDao.getFloorLimitAmount(ctx, tender, accountStatus);
/*     */ 
/*     */ 
/*     */               
/* 313 */               if (floorLimit > -1) {
/* 314 */                 double amountDouble = amount.doubleValue();
/* 315 */                 Double floorLimitParse = new Double(floorLimit);
/* 316 */                 double floorLimitDbl = floorLimitParse.doubleValue() / 100.0D;
/*     */                 
/* 318 */                 if (amountDouble <= floorLimitDbl) {
/*     */                   
/* 320 */                   responseCode = 1;
/* 321 */                   authorizationCode = StringUtils.leftPad(ticket.getUserName(), 8, "0");
/* 322 */                   authorizationType = "APROBACION POR LIMITE";
/*     */                 } 
/*     */               } 
/* 325 */             } catch (RuntimeException runtimeException) {}
/*     */           
/*     */           }
/*     */         
/*     */         }
/*     */       
/*     */       }
/*     */     }
/* 333 */     else if (responseCode == 1) {
/*     */       
/* 335 */       authorizationType = "ONLINE";
/* 336 */       authorizationCode = getAuthorizationCode(response);
/* 337 */       responseMap.put("pinpadResponseCode", "00");
/*     */     } 
/*     */ 
/*     */     
/* 341 */     if (responseCode != 1) {
/*     */ 
/*     */       
/* 344 */       if (authorizationCode == null) {
/* 345 */         reverse = true;
/*     */       }
/*     */       
/* 348 */       responseMap.put("authorizationCode", authorizationCode);
/* 349 */       responseMap.put("responseMessage", responseMessage);
/* 350 */       responseMap.put("authorizationType", authorizationType);
/* 351 */       if (responseMessage != null && responseMessage.length() > 2) {
/* 352 */         responseMap.put("messageCode", responseMessage.substring(0, 2));
/*     */       }
/* 354 */       ctx.put("cardPaymentNeedTelephonic", Boolean.TRUE);
/* 355 */       ctx.put("cardPaymentResponseMap", responseMap);
/* 356 */       ctx.put("authorizationCode", authorizationCode);
/*     */     } 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 364 */     String[] crmValues = null;
/* 365 */     if (isSaleTransaction && responseCode == 1) {
/*     */       
/* 367 */       int firstDayDiscountFactor = getPackedResponseValue(response, 14, 1);
/*     */       
/* 369 */       if (storeOptions.isTienda4DigitosVale1erDia() && storeOptions.isOpeningDiscountEnabled() && 
/* 370 */         !isLPC) {
/* 371 */         String firstDayDiscountFactorStr = firstDayDiscountFactor + "01";
/* 372 */         firstDayDiscountFactorStr = StringUtils.leftPad(firstDayDiscountFactorStr, 2, "0");
/*     */         try {
/* 374 */           firstDayDiscountFactor = (new Integer(firstDayDiscountFactorStr.substring(0, 1))).intValue();
/*     */         }
/* 376 */         catch (Throwable th) {
/* 377 */           logger.error("Error leyendo el indicador:" + th, th);
/*     */         } 
/*     */       } 
/*     */ 
/*     */       
/* 382 */       if (!storeOptions.isOpeningDiscountEnabled()) {
/* 383 */         String descriptorDiscount = getStringPackedResponseValue(response, 67, 1);
/*     */ 
/*     */         
/* 386 */         responseMap.put("openingDiscountDescriptor", descriptorDiscount);
/*     */       } 
/*     */ 
/*     */ 
/*     */ 
/*     */       
/* 392 */       responseMap.put("firstDayDiscountFactor", new Integer(firstDayDiscountFactor));
/*     */ 
/*     */ 
/*     */       
/* 396 */       byte[] responseForCrm = getResponseSubArray(response, 67, 9);
/* 397 */       logger.debug("crmResponse: " + new String(responseForCrm));
/* 398 */       for (int i = 0; i < responseForCrm.length; i++) {
/* 399 */         crmValues = fillInArray(crmValues, String.valueOf((char)responseForCrm[i]), i);
/*     */       }
/*     */       
/* 402 */       ctx.put("crmStrings", crmValues);
/*     */     } 
/*     */     
/* 405 */     responseMap.put("authorizationCode", authorizationCode);
/* 406 */     responseMap.put("responseMessage", responseMessage);
/* 407 */     responseMap.put("authorizationType", authorizationType);
/* 408 */     responseMap.put("responseCode", new Integer(responseCode));
/* 409 */     if (reverse) {
/* 410 */       ctx.put("cardPaymentSendReverse", Boolean.TRUE);
/*     */       
/* 412 */       ctx.put("cardPaymentMobileNotAuthorized", Boolean.TRUE);
/* 413 */       List resp = new ArrayList();
/* 414 */       resp.add(new Integer(responseCode));
/* 415 */       if (StringUtils.isEmpty(responseMessage)) {
/* 416 */         responseMessage = Messages.get("error.CICS_DIDNT_RECEIVE_MESSAGE");
/*     */       }
/* 418 */       resp.add(responseMessage);
/* 419 */       ctx.put("cardPaymentMobileNotAuthorizedMap", resp);
/*     */     } 
/* 421 */     ctx.put("authorizationCode", authorizationCode);
/*     */     
/* 423 */     if (ticket.getAccountPayment() != null) {
/* 424 */       ticket.getAccountPayment().setAuthorizationCode(authorizationCode);
/*     */     }
/*     */     
/* 427 */     if (ticket.getType().is(TransactionSubtype.PAYMENT_ON_ACCOUNT)) {
/* 428 */       byte consecutivoCheque = ((byte[])ctx.get("vtolStoreMessage"))[41];
/*     */       
/* 430 */       if (consecutivoCheque > 0 && (responseCode == 9 || responseCode == 4 || responseCode == 7 || responseCode == 1)) {
/*     */         
/* 432 */         List contextList = (List)ctx.get("paymentEjLines");
/* 433 */         List newList = new ArrayList();
/* 434 */         newList.add(" ");
/* 435 */         newList.add("CONSECUTIVO CHEQUE:" + consecutivoCheque);
/* 436 */         if (contextList != null) {
/* 437 */           contextList.addAll(newList);
/* 438 */           ctx.put("paymentEjLines", contextList);
/*     */         } else {
/* 440 */           ctx.put("paymentEjLines", newList);
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 445 */     ctx.put("cardPaymentResponseMap", responseMap);
/* 446 */     return null;
/*     */   }
/*     */   static Class array$B;
/*     */   private String[] fillInArray(String[] crmValues, String value, int i) {
/* 450 */     if (crmValues == null) {
/* 451 */       crmValues = new String[3];
/* 452 */       crmValues[0] = "";
/* 453 */       crmValues[1] = "";
/* 454 */       crmValues[2] = "";
/*     */     } 
/*     */     
/* 457 */     if (!StringUtils.isNumeric(value))
/* 458 */       return crmValues; 
/* 459 */     if (i < 3) {
/* 460 */       crmValues[0] = crmValues[0] + value;
/* 461 */       logger.debug("String de CRM para Sembrado de Dilisa: crmValues[0]:i:" + i + ":" + value);
/* 462 */     } else if (i < 6) {
/* 463 */       crmValues[1] = crmValues[1] + value;
/* 464 */       logger.debug("String de CRM para Sembrado de Dilisa: crmValues[1]:i:" + i + ":" + value);
/* 465 */     } else if (i < 9) {
/* 466 */       crmValues[2] = crmValues[2] + value;
/* 467 */       logger.debug("String de CRM para Sembrado de Dilisa: crmValues[2]:i:" + i + ":" + value);
/*     */     } 
/* 469 */     return crmValues;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessDILISAResponseRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */