/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.entities.PaymentTransaction;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.bcore.operations.exceptions.BcBusinessException;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.operations.payments.AddRedemptionMonederoLiverpoolOperation;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.IIncidentReportEwalletDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ValeData;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.Warning;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.text.SimpleDateFormat;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Calendar;
/*     */ import java.util.Date;
/*     */ import java.util.GregorianCalendar;
/*     */ import java.util.HashMap;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ProcessValeMonederoPaymentMessageRule
/*     */   extends ProcessMessageAbstractRule
/*     */ {
/*  42 */   public static final Logger logger = Logger.getLogger(ProcessValeMonederoPaymentMessageRule.class);
/*     */   
/*     */   protected String doIt(Context context) {
/*  45 */     (new ContextAssertions(context)).optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B)
/*  46 */       .optional("transaction", TicketLiverpool.class)
/*  47 */       .optional("paymentAmount", DecimalNumber.class)
/*  48 */       .optional("storeOptions", StoreLiverpoolOptions.class)
/*  49 */       .optional("consulting", Boolean.class);
/*     */     
/*  51 */     if (context.get("vtolStoreResponse") == null) {
/*  52 */       logger.debug("ProcessValeMonederoPaymentMessageRule-VTOL_STORE_RESPONSE null");
/*  53 */       return null;
/*     */     } 
/*  55 */     logger.debug("ProcessValeMonederoPaymentMessageRule-");
/*     */     
/*  57 */     byte[] response = (byte[])context.get("vtolStoreResponse");
/*     */ 
/*     */     
/*  60 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */ 
/*     */     
/*  63 */     int responseCode = (new Integer(ProcessMessageAbstractRule.getResponseCode(response))).intValue();
/*  64 */     if ((context.getBool("isEWallet", false) || context
/*  65 */       .getBool("validateAccountWallet", false)) && responseCode == 1 && ticket != null) {
/*     */       
/*  67 */       context.put("account", getAccountOriginalMED(response));
/*  68 */       ticket.setAccountEwalletRefund((String)context.get("account"));
/*     */       
/*  70 */       OperatorSession session = (OperatorSession)context.get("session");
/*     */ 
/*     */       
/*  73 */       TicketLiverpool ticketLiverpoolLeading = (TicketLiverpool)session.getSerializedTransaction().getTransaction();
/*     */ 
/*     */       
/*  76 */       boolean isSplitTrx = (ticketLiverpoolLeading.getSplitTickets().size() > 0);
/*     */ 
/*     */       
/*  79 */       if (!isSplitTrx) {
/*  80 */         session.getSerializedTransaction().setTransaction((Transaction)ticket);
/*     */       }
/*     */     } 
/*     */ 
/*     */     
/*  85 */     String responseMessage = ProcessMessageAbstractRule.getResponseValue(response);
/*     */ 
/*     */     
/*  88 */     if (context.getBool("isEWallet", false)) {
/*  89 */       context.put("responseMessage", responseMessage);
/*  90 */       Util.saveResponsePocket(context, responseCode);
/*  91 */       Util.saveRecordPocket(context, (IIncidentReportEwalletDAO)DaoFactory.create(IIncidentReportEwalletDAO.class));
/*     */     } 
/*     */     
/*  94 */     if (responseMessage == null || responseMessage.trim().equals("")) {
/*  95 */       responseMessage = Messages.get("error.CICS_DIDNT_RECEIVE_MESSAGE");
/*     */     }
/*     */     
/*  98 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */     
/* 100 */     DecimalNumber paymentAmount = (DecimalNumber)context.get("paymentAmount", new DecimalNumber(DecimalNumber.ZERO));
/*     */ 
/*     */ 
/*     */     
/* 104 */     boolean isConsulting = context.getBool("consulting", false);
/*     */     
/* 106 */     String account = (String)context.get("account");
/*     */ 
/*     */     
/* 109 */     if (responseCode != 1 && (responseCode != 9 || (responseCode == 9 && context
/* 110 */       .get("valeNumero") != null)) && ticket != null)
/*     */     {
/* 112 */       ProcessMessageAbstractRule.messageErrorResponse(ticket, response, responseMessage, account, context);
/*     */     }
/* 114 */     if (responseCode == 2) {
/* 115 */       byte[] buffer = new byte[1];
/* 116 */       System.arraycopy(response, 8, buffer, 0, 1);
/* 117 */       String code = PackUtil.getValueUnPack(buffer);
/*     */       
/* 119 */       if (code.equals("32") && 
/* 120 */         ticket != null) {
/* 121 */         List listMessageError = ticket.getListMessageError();
/*     */         
/* 123 */         if (listMessageError == null) {
/* 124 */           listMessageError = new ArrayList();
/*     */         }
/*     */         
/* 127 */         listMessageError.add("*" + code + "*  DEV. INVALID 2 *");
/*     */         
/* 129 */         ticket.setListMessageError(listMessageError);
/*     */       } 
/*     */ 
/*     */       
/* 133 */       if (ticket != null && ticket.getType().is(TransactionSubtypeLiverpool.RETURN)) {
/* 134 */         responseCode = 4;
/*     */       } else {
/* 136 */         if (isConsulting && responseMessage.startsWith("91")) {
/* 137 */           context.put("oldBalance", new DecimalNumber(DecimalNumber.ZERO));
/* 138 */           return null;
/*     */         } 
/* 140 */         ArrayList resp = new ArrayList();
/* 141 */         resp.add(new Integer(responseCode));
/* 142 */         resp.add(responseMessage);
/* 143 */         throw BcBusinessExceptionFactory.create(11013, resp.toArray());
/*     */       } 
/*     */     } 
/*     */     
/* 147 */     Boolean reversePayment = (Boolean)context.get("reversePayment");
/*     */ 
/*     */     
/* 150 */     if (responseCode == 9 && context.get("valeNumero") == null && (reversePayment == null || 
/* 151 */       !reversePayment.booleanValue()) && ticket != null && 
/* 152 */       !ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MONEDERO) && 
/* 153 */       !ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MONEDERO_PROMASS)) {
/* 154 */       context.put("reversePayment", Boolean.TRUE);
/*     */ 
/*     */       
/* 157 */       if (ticket.getType().is(TransactionSubtypeLiverpool.RETURN) && !ticket.isEmployeeTransaction() && responseCode != 9 && responseCode != 4 && responseCode == 7) {
/*     */ 
/*     */         
/* 160 */         context.put("responseCode", new Integer(responseCode));
/* 161 */         return null;
/*     */       } 
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 167 */     Integer accountType = (context.get("accountType") == null) ? (Integer)context.get("accountTypeMonedero") : (Integer)context.get("accountType");
/*     */     
/* 169 */     if (accountType == null) {
/* 170 */       accountType = new Integer(0);
/*     */     }
/*     */     
/* 173 */     if (ticket != null && ticket.getAdditionalSubType() != null && (ticket
/* 174 */       .getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MONEDERO) || ticket
/* 175 */       .getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MONEDERO_PROMASS)) && responseCode == 7 && 
/* 176 */       !ConstantsLiverpool.AccountType.VALE.equals(accountType)) {
/*     */       
/* 178 */       context.put("reversePayment", Boolean.TRUE);
/*     */ 
/*     */       
/* 181 */       if (ticket.getType().is(TransactionSubtypeLiverpool.RETURN) && !ticket.isEmployeeTransaction()) {
/* 182 */         context.put("responseCode", new Integer(responseCode));
/* 183 */         return null;
/*     */       } 
/*     */     } 
/*     */     
/* 187 */     DecimalNumber valeMonto = (DecimalNumber)context.get("valeMontoOriginal");
/*     */     
/* 189 */     if (accountType.equals(ConstantsLiverpool.AccountType.VALE) && valeMonto == null) {
/*     */       
/* 191 */       String amount = getStringPackedResponseValue(response, 10, 4);
/*     */       
/* 193 */       DecimalNumber monto = new DecimalNumber(amount);
/*     */       
/* 195 */       monto = monto.div(DecimalNumber.HUNDRED);
/*     */       
/* 197 */       if (ticket != null && ticket.getType().is(TransactionSubtypeLiverpool.RETURN)) {
/* 198 */         if (amount != null)
/*     */         {
/* 200 */           if (monto.doubleValue() > 0.0D) {
/* 201 */             context.put("valeMonto", monto);
/*     */           }
/*     */         }
/*     */       } else {
/* 205 */         if (responseCode != 1) {
/*     */ 
/*     */ 
/*     */           
/* 209 */           String valeCodigo = (String)context.get("valeCodigo");
/* 210 */           if (valeCodigo != null) {
/* 211 */             String stringAmount = StringUtils.right(valeCodigo, 8);
/* 212 */             if (stringAmount != null) {
/* 213 */               monto = (new DecimalNumber(stringAmount)).div(DecimalNumber.HUNDRED);
/*     */             }
/*     */           } 
/*     */         } 
/*     */         
/* 218 */         context.put("valeMonto", monto);
/*     */       } 
/*     */     } 
/* 221 */     logger.debug("OLM_vale responseCode:" + responseCode + " responseMessage=" + responseMessage);
/* 222 */     if (responseCode != 1) {
/*     */ 
/*     */ 
/*     */       
/* 226 */       boolean isValidValeTransaction = (ticket != null && ticket.getType().is(TransactionSubtype.RETURN) && (ticket.isEmployeeTransaction() || ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.REFUND_AGENCIA_VIAJES)));
/*     */ 
/*     */ 
/*     */       
/* 230 */       if (accountType.equals(ConstantsLiverpool.AccountType.MONEDERO_ELECTRONICO) || accountType
/* 231 */         .equals(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_ELECTRONICO_MSR) || accountType
/* 232 */         .equals(ConstantsLiverpool.AccountType.LPC) || accountType
/* 233 */         .equals(ConstantsLiverpool.AccountType.DILISA) || (accountType
/* 234 */         .equals(ConstantsLiverpool.AccountType.VALE) && isValidValeTransaction))
/*     */       {
/* 236 */         if (isConsulting) {
/* 237 */           throw new BcBusinessException(responseMessage, 11013);
/*     */         }
/*     */ 
/*     */         
/* 241 */         if ((ticket.getType() != null && ticket.getType().is(TransactionSubtypeLiverpool.SALE)) || ticket
/* 242 */           .getType().is(TransactionSubtypeLiverpool.PAYMENT_ON_ACCOUNT)) {
/*     */ 
/*     */           
/* 245 */           boolean isAddRedemptionMonederoOperation = (context.get("thisOperation") != null && context.get("thisOperation").equals(AddRedemptionMonederoLiverpoolOperation.class.getName()));
/*     */           
/* 247 */           if (isAddRedemptionMonederoOperation) {
/* 248 */             context.put("responseMessage", responseMessage);
/* 249 */             context.put("reversePayment", Boolean.TRUE);
/*     */           } else {
/* 251 */             ArrayList resp = new ArrayList();
/* 252 */             resp.add(new Integer(responseCode));
/* 253 */             resp.add(responseMessage);
/* 254 */             throw BcBusinessExceptionFactory.create(11013, resp.toArray());
/*     */           } 
/*     */         } 
/*     */ 
/*     */ 
/*     */         
/* 260 */         if (ticket.getType().is(TransactionSubtype.RETURN))
/*     */         {
/* 262 */           context.put("generateVale", Boolean.TRUE);
/* 263 */           context.put("rejectedTransaction", Boolean.TRUE);
/* 264 */           List warningList = (List)context.get("warningList");
/* 265 */           Warning warning = new Warning();
/* 266 */           if (warningList == null) {
/* 267 */             warningList = new ArrayList();
/*     */           }
/* 269 */           ArrayList resp = new ArrayList();
/* 270 */           resp.add(new Integer(responseCode));
/* 271 */           resp.add(responseMessage);
/* 272 */           warning.setMessage(Messages.get("error.CICS_ERROR_RESPONSE", resp.toArray()));
/* 273 */           warningList.add(warning);
/* 274 */           context.put("warningList", warningList);
/* 275 */           context.put("responseCode", new Integer(responseCode));
/*     */         
/*     */         }
/*     */       
/*     */       }
/*     */       else
/*     */       {
/* 282 */         if (valeMonto == null) {
/* 283 */           ArrayList resp = new ArrayList();
/* 284 */           resp.add(new Integer(responseCode));
/* 285 */           resp.add(responseMessage);
/* 286 */           throw BcBusinessExceptionFactory.create(11013, resp.toArray());
/*     */         } 
/*     */         
/* 289 */         if (valeMonto.less(paymentAmount)) {
/* 290 */           paymentAmount = valeMonto;
/* 291 */           context.put("paymentAmount", paymentAmount);
/*     */         } 
/*     */         
/* 294 */         context.put("isVale", Boolean.TRUE);
/* 295 */         context.put("oldBalance", valeMonto);
/* 296 */         DecimalNumber saldoActual = valeMonto.sub(ticket.getTotalBalance());
/* 297 */         context.put("actualBalance", saldoActual);
/*     */ 
/*     */ 
/*     */ 
/*     */         
/* 302 */         String vale = (String)context.get("valeNumero");
/*     */         
/* 304 */         context.put("responseCode", new Integer(responseCode));
/*     */         
/* 306 */         if (saldoActual.doubleValue() > 0.0D) {
/* 307 */           ValeData valeDto = new ValeData();
/* 308 */           DecimalNumber saldoVale = (saldoActual.doubleValue() > 0.0D) ? saldoActual : new DecimalNumber(0);
/* 309 */           valeDto.setAmount(saldoVale);
/* 310 */           valeDto.setNumber(vale);
/*     */           
/* 312 */           String amountString = saldoVale.toString();
/* 313 */           amountString = StringUtils.remove(amountString, ".");
/* 314 */           amountString = StringUtils.remove(amountString, ",");
/*     */           
/* 316 */           String amountStr = amountString;
/*     */           
/* 318 */           if (amountString != null && amountString.length() > 8) {
/* 319 */             amountStr = StringUtils.left(amountString, 8);
/*     */           }
/* 321 */           amountStr = StringUtils.leftPad(amountStr, 8, "0");
/* 322 */           valeDto.setBarcode(vale + amountStr);
/*     */ 
/*     */           
/* 325 */           if (vale.length() == 18) {
/* 326 */             String storeCode = StringUtils.mid(vale, 1, 4);
/* 327 */             String terminalCode = StringUtils.mid(vale, 5, 4);
/* 328 */             String consecutivo = StringUtils.mid(vale, 9, 7);
/* 329 */             String dv1 = StringUtils.mid(vale, 16, 1);
/*     */             
/* 331 */             String mascara = Util.mascaraVale();
/* 332 */             String dv2 = StringUtils.mid(vale, 17, 1);
/* 333 */             valeDto.setNumControl(Util.getNumControlVale(mascara, storeCode, terminalCode, consecutivo, dv1, dv2, true));
/* 334 */             valeDto.setValeTlog("8" + storeCode + terminalCode + consecutivo + dv1);
/* 335 */           } else if (vale.length() == 22) {
/* 336 */             String mascara = StringUtils.mid(vale, 0, 4);
/* 337 */             String storeCode = StringUtils.mid(vale, 5, 4);
/* 338 */             String terminalCode = StringUtils.mid(vale, 9, 4);
/* 339 */             String consecutivo = StringUtils.mid(vale, 13, 7);
/* 340 */             String dv1 = StringUtils.mid(vale, 20, 1);
/* 341 */             String dv2 = StringUtils.mid(vale, 21, 1);
/* 342 */             valeDto.setNumControl(Util.getNumControlVale(mascara, storeCode, terminalCode, consecutivo, dv1, dv2, true));
/* 343 */             valeDto.setValeTlog("8" + storeCode + terminalCode + consecutivo + dv1);
/* 344 */           } else if (vale.length() == 23) {
/* 345 */             String mascara = StringUtils.mid(vale, 0, 5);
/* 346 */             String storeCode = StringUtils.mid(vale, 6, 4);
/* 347 */             String terminalCode = StringUtils.mid(vale, 10, 4);
/* 348 */             String consecutivo = StringUtils.mid(vale, 14, 7);
/* 349 */             String dv1 = StringUtils.mid(vale, 21, 1);
/* 350 */             String dv2 = StringUtils.mid(vale, 22, 1);
/* 351 */             valeDto.setNumControl(Util.getNumControlVale(mascara, storeCode, terminalCode, consecutivo, dv1, dv2, true));
/* 352 */             valeDto.setValeTlog("8" + storeCode + terminalCode + consecutivo + dv1);
/*     */           } 
/* 354 */           context.put("rejectedTransaction", Boolean.TRUE);
/* 355 */           context.put("valeVuelto", valeDto);
/*     */         }
/*     */       
/*     */       }
/*     */     
/*     */     } else {
/*     */       
/* 362 */       String saldoAmountValue = getStringPackedResponseValue(response, 10, 4);
/* 363 */       DecimalNumber saldoActual = (new DecimalNumber(saldoAmountValue, 2)).div(DecimalNumber.HUNDRED);
/*     */       
/* 365 */       DecimalNumber saldoAnterior = saldoActual;
/*     */       
/* 367 */       DecimalNumber saldoPromociones = new DecimalNumber(0);
/*     */ 
/*     */ 
/*     */ 
/*     */       
/* 372 */       if (ticket != null) {
/*     */         
/* 374 */         if (ticket.getType().is(TransactionSubtype.SALE) || ticket
/* 375 */           .getType().is(TransactionSubtype.PAYMENT_ON_ACCOUNT)) {
/*     */ 
/*     */ 
/*     */           
/* 379 */           paymentAmount = ticket.getTotalBalance();
/*     */ 
/*     */           
/* 382 */           if (storeOptions != null && storeOptions.getMaxAmountMonederoAllowed() != null && 
/* 383 */             paymentAmount.doubleValue() > storeOptions.getMaxAmountMonederoAllowed().doubleValue()) {
/* 384 */             paymentAmount = new DecimalNumber(storeOptions.getMaxAmountMonederoAllowed().doubleValue());
/*     */           }
/*     */ 
/*     */           
/* 388 */           if (saldoActual.compareTo(ticket.getTotalBalance()) < 0) {
/* 389 */             paymentAmount = saldoActual;
/*     */           }
/*     */ 
/*     */           
/* 393 */           context.put("paymentAmount", paymentAmount);
/* 394 */           saldoActual = saldoActual.sub(paymentAmount);
/* 395 */           context.put("actualBalance", saldoActual);
/*     */         }
/* 397 */         else if (ticket.getType().is(TransactionSubtype.RETURN) && !ticket.isEmployeeTransaction()) {
/* 398 */           saldoActual = saldoActual.add(paymentAmount);
/* 399 */           context.put("actualBalance", saldoActual);
/* 400 */           saldoPromociones = saldoPromociones.add(paymentAmount);
/* 401 */           ticket.setMonederoElectronicoEmision(account);
/*     */         } 
/*     */       } else {
/* 404 */         context.put("actualBalance", saldoActual);
/*     */       } 
/*     */       
/* 407 */       if (accountType.equals(ConstantsLiverpool.AccountType.VALE)) {
/*     */         
/* 409 */         context.put("isVale", Boolean.TRUE);
/*     */         
/* 411 */         if (saldoActual.greater(DecimalNumber.ZERO))
/*     */         {
/*     */ 
/*     */           
/* 415 */           if (ticket != null) {
/* 416 */             if (ticket.getType().is(TransactionSubtype.SALE)) {
/*     */               
/* 418 */               if (context.get("valeNumero") != null)
/*     */               {
/* 420 */                 String vale = (String)context.get("valeNumero");
/*     */ 
/*     */                 
/* 423 */                 SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
/* 424 */                 Calendar calendar = GregorianCalendar.getInstance();
/* 425 */                 calendar.set(1, calendar.get(1) + 1);
/* 426 */                 Date date = calendar.getTime();
/*     */                 
/* 428 */                 String amountString = saldoActual.toString();
/* 429 */                 amountString = StringUtils.remove(amountString, ".");
/* 430 */                 amountString = StringUtils.remove(amountString, ",");
/*     */                 
/* 432 */                 String amountStr = amountString;
/*     */                 
/* 434 */                 if (amountString != null && amountString.length() > 8) {
/* 435 */                   amountStr = StringUtils.left(amountString, 8);
/*     */                 }
/*     */                 
/* 438 */                 amountStr = StringUtils.leftPad(amountStr, 8, "0");
/*     */                 
/* 440 */                 ValeData valeDto = new ValeData();
/* 441 */                 valeDto.setAmount(saldoActual);
/* 442 */                 valeDto.setExpirationDate(sdf.format(date));
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */                 
/* 452 */                 if (vale.length() == 18) {
/* 453 */                   String mascara = "";
/* 454 */                   if (context.get("mascaraVale") != null) {
/* 455 */                     mascara = (String)context.get("mascaraVale");
/*     */                   }
/* 457 */                   String storeCode = StringUtils.mid(vale, 1, 4);
/* 458 */                   String terminalCode = StringUtils.mid(vale, 5, 4);
/* 459 */                   String consecutivo = StringUtils.mid(vale, 9, 7);
/* 460 */                   String dv1 = StringUtils.mid(vale, 16, 1);
/* 461 */                   String numeroVale = "8" + storeCode + terminalCode + consecutivo + dv1;
/* 462 */                   valeDto.setValeTlog(numeroVale);
/* 463 */                   String dv2 = Util.getDigitoValeMonto(saldoActual, numeroVale);
/* 464 */                   valeDto.setNumControl(Util.getNumControlVale(mascara, storeCode, terminalCode, consecutivo, dv1, dv2, true));
/* 465 */                   valeDto.setBarcode(mascara + numeroVale + dv2 + amountStr);
/* 466 */                   valeDto.setNumber(numeroVale);
/* 467 */                 } else if (vale.length() == 22) {
/* 468 */                   String mascara = StringUtils.mid(vale, 0, 4);
/* 469 */                   String storeCode = StringUtils.mid(vale, 5, 4);
/* 470 */                   String terminalCode = StringUtils.mid(vale, 9, 4);
/* 471 */                   String consecutivo = StringUtils.mid(vale, 13, 7);
/* 472 */                   String dv1 = StringUtils.mid(vale, 20, 1);
/* 473 */                   String numeroVale = "8" + storeCode + terminalCode + consecutivo + dv1;
/* 474 */                   valeDto.setValeTlog(numeroVale);
/* 475 */                   String dv2 = Util.getDigitoValeMonto(saldoActual, numeroVale);
/* 476 */                   valeDto.setNumControl(Util.getNumControlVale(mascara, storeCode, terminalCode, consecutivo, dv1, dv2, true));
/* 477 */                   valeDto.setBarcode(mascara + numeroVale + dv2 + amountStr);
/* 478 */                   valeDto.setNumber(numeroVale);
/* 479 */                 } else if (vale.length() == 23) {
/* 480 */                   String mascara = StringUtils.mid(vale, 0, 5);
/* 481 */                   String storeCode = StringUtils.mid(vale, 6, 4);
/* 482 */                   String terminalCode = StringUtils.mid(vale, 10, 4);
/* 483 */                   String consecutivo = StringUtils.mid(vale, 14, 7);
/* 484 */                   String dv1 = StringUtils.mid(vale, 21, 1);
/* 485 */                   String numeroVale = "8" + storeCode + terminalCode + consecutivo + dv1;
/* 486 */                   valeDto.setValeTlog(numeroVale);
/* 487 */                   String dv2 = Util.getDigitoValeMonto(saldoActual, numeroVale);
/* 488 */                   valeDto.setNumControl(Util.getNumControlVale(mascara, storeCode, terminalCode, consecutivo, dv1, dv2, true));
/* 489 */                   valeDto.setBarcode(mascara + numeroVale + dv2 + amountStr);
/* 490 */                   valeDto.setNumber(numeroVale);
/*     */                 } 
/* 492 */                 context.put("valeVuelto", valeDto);
/*     */               }
/*     */             
/* 495 */             } else if (ticket.getType().is(TransactionSubtype.RETURN) && ticket.isEmployeeTransaction()) {
/*     */               
/* 497 */               if (context.get("paymentAmount") != null && context
/* 498 */                 .get("valeNumero") != null) {
/*     */                 
/* 500 */                 String vale = (String)context.get("valeNumero");
/*     */                 
/* 502 */                 String dv2 = Util.getDigitoValeMonto((DecimalNumber)context.get("paymentAmount"), vale);
/*     */                 
/* 504 */                 String valeNumber = vale + dv2;
/*     */ 
/*     */ 
/*     */                 
/* 508 */                 String expirationDate = getStringPackedResponseValue(response, 15, 4);
/* 509 */                 ValeData valeDto = new ValeData();
/* 510 */                 valeDto.setNumber(valeNumber);
/* 511 */                 valeDto.setValeTlog(valeNumber);
/* 512 */                 valeDto.setExpirationDate(expirationDate);
/* 513 */                 valeDto.setAmount((DecimalNumber)context.get("paymentAmount"));
/* 514 */                 valeDto.setDv2(dv2);
/*     */                 
/* 516 */                 context.put("valeVuelto", valeDto);
/*     */               } 
/*     */             } 
/*     */           }
/*     */         }
/*     */       } 
/*     */       
/* 523 */       DecimalNumber saldoDevoluciones = new DecimalNumber(0, 2);
/*     */       
/* 525 */       DecimalNumber montoPromocion = new DecimalNumber(0, 2);
/* 526 */       DecimalNumber montoMonedero = new DecimalNumber(0, 2);
/* 527 */       DecimalNumber montoDevolucion = new DecimalNumber(0, 2);
/* 528 */       if (response.length >= 83) {
/*     */         
/*     */         try {
/* 531 */           montoPromocion = (new DecimalNumber(getStringPackedResponseValue(response, 68, 5), 2)).div(DecimalNumber.HUNDRED);
/*     */           
/* 533 */           montoMonedero = (new DecimalNumber(getStringPackedResponseValue(response, 73, 5), 2)).div(DecimalNumber.HUNDRED);
/*     */           
/* 535 */           montoDevolucion = (new DecimalNumber(getStringPackedResponseValue(response, 78, 5), 2)).div(DecimalNumber.HUNDRED);
/*     */           
/* 537 */           DecimalNumber totalMonederoAmount = montoPromocion.add(montoMonedero);
/* 538 */           totalMonederoAmount = totalMonederoAmount.add(montoDevolucion);
/*     */ 
/*     */           
/* 541 */           if (totalMonederoAmount.doubleValue() != saldoAnterior.doubleValue() && totalMonederoAmount
/* 542 */             .doubleValue() > 500000.0D) {
/* 543 */             logger.debug(":STS:Error de consistencia en los monederos. Se loggean los montos\n:STS:montoPromocion:" + montoPromocion + "\n:STS:montoMonedero:" + montoMonedero + "\n:STS:montoDevolucion:" + montoDevolucion + "\n:STS:RESPONSE:" + new String(response));
/*     */ 
/*     */           
/*     */           }
/*     */         
/*     */         }
/* 549 */         catch (Exception e) {
/* 550 */           logger.error("Error en tipo de dato promocion:" + getStringPackedResponseValue(response, 68, 5) + " monedero:" + 
/* 551 */               getStringPackedResponseValue(response, 73, 5) + " devolucion:" + 
/* 552 */               getStringPackedResponseValue(response, 78, 5));
/*     */         } 
/*     */       } else {
/* 555 */         logger.debug("Longitud de respuesta menor a 83, no se puede obtener montos de promocion, monedero y devolucion");
/*     */       } 
/*     */       
/* 558 */       Map mapa = new HashMap();
/*     */       
/* 560 */       if (account != null) {
/*     */         
/* 562 */         mapa.put("account", account);
/* 563 */         String paddedMonedero = StringUtils.rightPad(account, 24, "0");
/* 564 */         String incomingMonedero = getStringPackedResponseValue(response, 14, 12);
/* 565 */         if (!paddedMonedero.equalsIgnoreCase(incomingMonedero)) {
/* 566 */           logger.debug(":STS:Error en el monedero del mensaje de respuesta. Monedero de la transaccion: " + incomingMonedero + " Monedero del mensaje: " + paddedMonedero);
/*     */           
/* 568 */           logger.debug(":STS:El mensaje completo: " + new String(response));
/*     */         } 
/*     */       } 
/*     */       
/* 572 */       context.put("promoBalance", saldoPromociones);
/* 573 */       context.put("oldBalance", saldoAnterior);
/* 574 */       context.put("refundBalance", saldoDevoluciones);
/* 575 */       context.put("responseMessage", responseMessage);
/* 576 */       context.put("responseCode", new Integer(responseCode));
/* 577 */       context.put("montoPromocion", montoPromocion);
/* 578 */       context.put("montoMonedero", montoMonedero);
/* 579 */       context.put("montoDev", montoDevolucion);
/*     */       
/* 581 */       mapa.put("promoBalance", saldoPromociones);
/* 582 */       mapa.put("oldBalance", saldoAnterior);
/* 583 */       mapa.put("refundBalance", saldoDevoluciones);
/* 584 */       mapa.put("responseMessage", responseMessage);
/* 585 */       mapa.put("responseCode", new Integer(responseCode));
/* 586 */       mapa.put("montoPromocion", montoPromocion);
/* 587 */       mapa.put("montoMonedero", montoMonedero);
/* 588 */       mapa.put("montoDev", montoDevolucion);
/*     */       
/* 590 */       String authorizationCode = getAuthorizationCode(response);
/* 591 */       if (authorizationCode != null) {
/* 592 */         context.put("authorizationCode", authorizationCode);
/* 593 */         mapa.put("authorizationCode", authorizationCode);
/* 594 */         boolean isRefund = (ticket != null && ticket.getType().is(TransactionSubtypeLiverpool.RETURN));
/* 595 */         if (isRefund && 
/* 596 */           ticket.getPayments().size() > 0) {
/* 597 */           String idTokenEWallet = (String)context.get("idTokenEWallet");
/* 598 */           String aut = (String)((PaymentTransaction)ticket.getPayments().get(ticket.getPayments().size() - 1)).getAdditionalData("authorization_code");
/* 599 */           if (aut == null && idTokenEWallet != null) {
/* 600 */             ((PaymentTransaction)ticket.getPayments().get(ticket.getPayments().size() - 1)).putAdditionalData("authorization_code", authorizationCode);
/*     */           }
/*     */         } 
/*     */       } 
/*     */ 
/*     */       
/* 606 */       if (ticket != null && ticket.getType().is(TransactionSubtype.RETURN)) {
/* 607 */         ticket.setMapaRefund(mapa);
/*     */       }
/*     */     } 
/*     */     
/* 611 */     return null;
/*     */   }
/*     */   
/*     */   static Class array$B;
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessValeMonederoPaymentMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */