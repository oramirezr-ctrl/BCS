/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.items.ServicioCps;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.InfoGuga;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.text.SimpleDateFormat;
/*     */ import java.util.Date;
/*     */ import java.util.Iterator;
/*     */ import java.util.Map;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GenerateBankCorrespondentMessageRule
/*     */   extends GenerateVtolStoreMessageRule
/*     */ {
/*  25 */   private final String ACQUIRING_INSTITUTION_IDENTIFICATION = "102015000005";
/*     */ 
/*     */   
/*  28 */   private final String CAMPO_REFERENCIA_GUGA = "REFERENCIA";
/*  29 */   private final String CAMPO_MONTO_GUGA = "MONTO";
/*  30 */   private final String CAMPO_COMISION_GUGA = "COMISION";
/*     */   
/*  32 */   private final String NM = "NM";
/*     */ 
/*     */   
/*  35 */   private final String CAMPO_TOKENR1_GUGA = "TOKENR1";
/*  36 */   private final String CAMPO_TOKENES_GUGA = "TOKENES";
/*     */ 
/*     */   
/*  39 */   private final String CAMPO_TOKENES_Q1_GUGA = "Q1";
/*  40 */   private final String CAMPO_TOKENES_Q2_GUGA = "Q2";
/*  41 */   private final String CAMPO_TOKENES_04_GUGA = "04";
/*  42 */   private final String CAMPO_TOKENES_C0_GUGA = "C0";
/*  43 */   private final String CAMPO_TOKENES_C4_GUGA = "C4";
/*  44 */   private final String CAMPO_TOKENES_Ez_GUGA = "Ez";
/*     */   
/*     */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/*  47 */     (new ContextAssertions(context)).mandatory("bankCorrespondentMessageType", String.class)
/*  48 */       .mandatory("reference", String.class);
/*     */     
/*  50 */     StringBuffer str = new StringBuffer();
/*  51 */     String messageType = (String)context.get("bankCorrespondentMessageType");
/*  52 */     this.logger.debug("messageType: " + messageType);
/*     */     
/*  54 */     if (messageType != null && "0".equals(messageType)) {
/*  55 */       vtolStoreMessage.setTipo_mensaje("9");
/*  56 */     } else if (messageType != null && "2".equals(messageType)) {
/*  57 */       vtolStoreMessage.setTipo_mensaje("0");
/*  58 */     } else if (messageType != null && "7".equals(messageType)) {
/*  59 */       vtolStoreMessage.setTipo_mensaje("7");
/*     */     } else {
/*  61 */       vtolStoreMessage.setTipo_mensaje("1");
/*     */     } 
/*  63 */     this.logger.debug("MessageTypeEnviado: " + vtolStoreMessage);
/*     */     
/*  65 */     String reference = (String)context.get("reference");
/*     */     
/*  67 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */ 
/*     */     
/*  70 */     vtolStoreMessage.setIndicadores_1(ticket.getTransactionID().getTransactionNumber().toString());
/*     */     
/*  72 */     beginGugaInformationForticket(context, ticket);
/*     */ 
/*     */     
/*  75 */     vtolStoreMessage.setCodigo_trasaccion("54");
/*     */ 
/*     */     
/*  78 */     vtolStoreMessage.setStatusC("00");
/*     */ 
/*     */ 
/*     */     
/*  82 */     DecimalNumber amount = null;
/*  83 */     String montReference = null;
/*  84 */     if (context.get("amountsListServicesPaymentAndExternalCards") != null) {
/*  85 */       amount = new DecimalNumber((DecimalNumber)context.get("amountsListServicesPaymentAndExternalCards"));
/*  86 */     } else if (context.get("selectedAmountServicesPaymentAndExternalCards") != null) {
/*  87 */       amount = new DecimalNumber(context.get("selectedAmountServicesPaymentAndExternalCards").toString());
/*     */     } 
/*  89 */     String cleanImport = "";
/*  90 */     if (amount != null) {
/*  91 */       cleanImport = amount.newScale().toString().replaceAll("[.|,]", "");
/*     */     }
/*     */ 
/*     */     
/*  95 */     vtolStoreMessage.setMonto_regular(cleanImport);
/*     */ 
/*     */     
/*  98 */     vtolStoreMessage.setFuture2(reference);
/*     */ 
/*     */     
/* 101 */     vtolStoreMessage.setReferencia_ACC(StringUtils.leftPad("0", 12, "0"));
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*     */     try {
/* 108 */       vtolStoreMessage.setInfo_gral_t2(createInfoGralT2(context, ticket));
/* 109 */     } catch (Exception e) {
/* 110 */       this.logger.error("Error:: " + e, e);
/*     */     } 
/*     */ 
/*     */     
/*     */     try {
/* 115 */       vtolStoreMessage.setInfo_gral_t3(createInfoGralT3(str, context, ticket));
/* 116 */     } catch (Exception e) {
/* 117 */       this.logger.error("Error:: " + e, e);
/*     */     } 
/*     */ 
/*     */     
/* 121 */     vtolStoreMessage.setConsecutivo_debito("");
/*     */ 
/*     */     
/* 124 */     vtolStoreMessage.setConsecutivo_credito("");
/*     */     
/* 126 */     super.doItMessage(context, vtolStoreMessage);
/*     */     
/* 128 */     return null;
/*     */   }
/*     */   
/*     */   private void beginGugaInformationForticket(Context context, TicketLiverpool ticket) {
/* 132 */     InfoGuga infG = null;
/*     */     
/* 134 */     if (ticket.getInfoGuga() == null) {
/* 135 */       infG = new InfoGuga();
/*     */     } else {
/* 137 */       infG = ticket.getInfoGuga();
/*     */     } 
/*     */     
/* 140 */     if (context.get("reference") != null) {
/* 141 */       infG.setReference(context.get("reference").toString());
/*     */     }
/*     */     
/* 144 */     if (context.get("selectedServiceObject") != null) {
/* 145 */       ServicioCps serv = null;
/* 146 */       serv = (ServicioCps)context.get("selectedServiceObject");
/*     */       
/* 148 */       if (serv != null) {
/* 149 */         infG.setSelectedService(serv);
/*     */       }
/*     */     } 
/*     */ 
/*     */     
/* 154 */     if (context.get("selectedOptionPaymentOfServicesAndExternalCards") != null) {
/* 155 */       infG.setOperationFlowForGuga(context.get("selectedOptionPaymentOfServicesAndExternalCards").toString());
/*     */     }
/*     */     
/* 158 */     ticket.setInfoGuga(infG);
/*     */   }
/*     */   
/*     */   private String infoGralTerminos(StringBuffer str, Context context) {
/* 162 */     DecimalNumber amountCommission = null;
/* 163 */     String amountCommissionStr = "0.00";
/*     */     
/* 165 */     if (context.get("selectedServiceObject") != null) {
/* 166 */       ServicioCps serv = (ServicioCps)context.get("selectedServiceObject");
/* 167 */       if (serv.getComision() != null && !StringUtils.isEmpty(serv.getComision())) {
/* 168 */         amountCommissionStr = serv.getComision();
/* 169 */         context.put("commissionServicesPaymentAndExternalCards", serv.getComision());
/*     */       } 
/*     */     } 
/* 172 */     amountCommission = new DecimalNumber(amountCommissionStr);
/*     */     
/* 174 */     String cleanImport = "";
/* 175 */     str.delete(0, str.length());
/* 176 */     if (amountCommission != null) {
/* 177 */       cleanImport = replaceAmountsToSendGuga(amountCommission);
/*     */     }
/* 179 */     str.append(StringUtils.leftPad(cleanImport, 10, "0"));
/* 180 */     str.append(StringUtils.leftPad("", 5, "0"));
/* 181 */     return str.toString();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private byte[] createInfoGralT2(Context context, TicketLiverpool ticket) throws Exception {
/* 191 */     String referenceTxNumber = "0";
/* 192 */     String accountIdentification = "0";
/* 193 */     String skuServiceProvider = "0";
/* 194 */     String str = "";
/* 195 */     String filler = "";
/*     */     
/* 197 */     if (ticket != null) {
/* 198 */       referenceTxNumber = ticket.getTransactionID().getTransactionNumber().toString();
/* 199 */       accountIdentification = ticket.getUserId().toString();
/*     */     } 
/*     */     
/* 202 */     if (context.get("selectedServiceObject") != null) {
/* 203 */       ServicioCps srv = null;
/* 204 */       srv = (ServicioCps)context.get("selectedServiceObject");
/* 205 */       skuServiceProvider = srv.getSkuGuga();
/*     */     } 
/*     */ 
/*     */     
/* 209 */     str = str.concat(StringUtils.leftPad(accountIdentification, 10, "0"));
/*     */ 
/*     */     
/* 212 */     str = str.concat(StringUtils.leftPad(skuServiceProvider, 13, "0"));
/*     */ 
/*     */     
/* 215 */     str = str.concat(StringUtils.rightPad(filler, 15, " "));
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 220 */     return str.getBytes("ASCII");
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private byte[] createInfoGralT3(StringBuffer str, Context context, TicketLiverpool ticket) throws Exception {
/* 232 */     DecimalNumber transactionAmount = null;
/* 233 */     DecimalNumber amountCommission = null;
/* 234 */     SimpleDateFormat TransmissionDF = new SimpleDateFormat("MMddHHmmss");
/* 235 */     SimpleDateFormat TimePosDF = new SimpleDateFormat("HHmmss");
/* 236 */     SimpleDateFormat DatePosDF = new SimpleDateFormat("MMdd");
/* 237 */     Date actualDate = new Date();
/* 238 */     String referenceTxNumber = "0";
/* 239 */     String skuServiceProvider = "0";
/* 240 */     String userIdentification = "0";
/* 241 */     String ipPos = "0.0.0.0";
/* 242 */     String referencePayment = "0";
/* 243 */     String codigoRespuestaGuga = null;
/* 244 */     String numeroAutorizacionRespuestaGuga = null;
/*     */     
/* 246 */     str.delete(0, str.length());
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
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 340 */     str.append(createDataForGugaElement110(context, ticket));
/* 341 */     return StringUtils.rightPad(str.toString(), 480, " ").getBytes();
/*     */   }
/*     */   
/*     */   private String replaceAmountsToSendGuga(DecimalNumber amount) {
/* 345 */     String cleanAmount = "";
/* 346 */     cleanAmount = amount.newScale().toString().replaceAll("[.|,]", "");
/* 347 */     return cleanAmount;
/*     */   }
/*     */   
/*     */   private String createTerminalIDForAdditionaData48(TicketLiverpool ticket) {
/* 351 */     StringBuffer str = new StringBuffer();
/* 352 */     String group = "0";
/* 353 */     String chain = "0";
/*     */     
/* 355 */     String storeCode = "0";
/* 356 */     String TerminalCode = "0";
/*     */     
/* 358 */     storeCode = ticket.getStoreCode();
/* 359 */     TerminalCode = ticket.getTerminalCode();
/*     */     
/* 361 */     str.append(StringUtils.leftPad(group, 4, "0"));
/* 362 */     str.append(StringUtils.leftPad(chain, 5, "0"));
/* 363 */     str.append(StringUtils.leftPad(storeCode, 5, "0"));
/* 364 */     str.append(StringUtils.leftPad(TerminalCode, 4, "0"));
/*     */     
/* 366 */     return str.toString();
/*     */   }
/*     */   
/*     */   private String createDataForGugaElemen61(Context context, TicketLiverpool ticket) {
/* 370 */     StringBuffer str = new StringBuffer();
/* 371 */     DecimalNumber transactionAmount = null;
/* 372 */     DecimalNumber amountCommission = null;
/* 373 */     SimpleDateFormat TransmissionDF = new SimpleDateFormat("MMddHHmmss");
/* 374 */     Date actualDate = new Date();
/* 375 */     String referenceTxNumber = "0";
/* 376 */     String referencePayment = "0";
/* 377 */     String numeroAutorizacionRespuestaGuga = null;
/* 378 */     String codigoRespuestaGuga = "0";
/*     */     
/* 380 */     if (context.get("selectedAmountServicesPaymentAndExternalCards") != null) {
/* 381 */       transactionAmount = new DecimalNumber(context.get("selectedAmountServicesPaymentAndExternalCards").toString());
/*     */     } else {
/* 383 */       transactionAmount = new DecimalNumber("0.00");
/*     */     } 
/*     */     
/* 386 */     if (context.get("reference") != null) {
/* 387 */       referencePayment = context.get("reference").toString().trim();
/*     */     }
/*     */     
/* 390 */     if (context.get("commissionServicesPaymentAndExternalCards") != null) {
/* 391 */       amountCommission = new DecimalNumber(context.get("commissionServicesPaymentAndExternalCards").toString());
/*     */     } else {
/* 393 */       amountCommission = new DecimalNumber("0.00");
/*     */     } 
/*     */     
/* 396 */     if (ticket != null) {
/* 397 */       referenceTxNumber = ticket.getTransactionID().getTransactionNumber().toString();
/*     */     }
/*     */     
/* 400 */     if (context.get("gugaResponseCode") != null) {
/* 401 */       codigoRespuestaGuga = context.get("gugaResponseCode").toString();
/* 402 */     } else if (ticket != null && 
/* 403 */       ticket.getInfoGuga().getLastResponseCodeGuga() != null) {
/* 404 */       codigoRespuestaGuga = context.get(ticket.getInfoGuga().getLastResponseCodeGuga()).toString();
/*     */     } 
/*     */ 
/*     */     
/* 408 */     if (context.get("gugaResponseAuthorizationIdentification") != null) {
/* 409 */       numeroAutorizacionRespuestaGuga = context.get("gugaResponseAuthorizationIdentification").toString();
/*     */     }
/*     */     
/* 412 */     str.append(StringUtils.leftPad(replaceAmountsToSendGuga(transactionAmount), 10, "0"));
/* 413 */     str.append(StringUtils.leftPad(TransmissionDF.format(actualDate), 10, "0"));
/* 414 */     str.append(StringUtils.leftPad(replaceAmountsToSendGuga(amountCommission), 10, "0"));
/* 415 */     str.append(referencePayment);
/* 416 */     str.append("102015000005");
/* 417 */     str.append(StringUtils.leftPad(referenceTxNumber, 12, "0"));
/*     */     
/* 419 */     str.append(StringUtils.leftPad(numeroAutorizacionRespuestaGuga, 6, "0"));
/* 420 */     str.append(StringUtils.leftPad(codigoRespuestaGuga, 2, "0"));
/*     */     
/* 422 */     return Util.generaSha256(referencePayment, str.toString());
/*     */   }
/*     */   
/*     */   private String createDataForGugaElement110(Context context, TicketLiverpool ticket) {
/* 426 */     StringBuffer str = new StringBuffer();
/* 427 */     String referencePayment = "0";
/* 428 */     String nipBankCorrespondent = null;
/* 429 */     Integer tamanioString = new Integer(0);
/* 430 */     DecimalNumber transactionAmount = null;
/* 431 */     DecimalNumber amountCommission = new DecimalNumber("0.00");
/* 432 */     String fieldsSeparator = ";";
/* 433 */     String ValuesSeparator = "!";
/*     */ 
/*     */     
/* 436 */     if (context.get("reference") != null) {
/* 437 */       referencePayment = context.get("reference").toString().trim();
/*     */     }
/*     */     
/* 440 */     if (context.get("selectedAmountServicesPaymentAndExternalCards") != null) {
/* 441 */       transactionAmount = new DecimalNumber(context.get("selectedAmountServicesPaymentAndExternalCards").toString());
/*     */     } else {
/* 443 */       transactionAmount = new DecimalNumber("0.00");
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 448 */     if (ticket.getInfoGuga().getSelectedService() != null && ticket.getInfoGuga().getSelectedService().getSkuComission() != null && 
/* 449 */       context.get("commissionServicesPaymentAndExternalCards") != null) {
/* 450 */       amountCommission = new DecimalNumber(context.get("commissionServicesPaymentAndExternalCards").toString());
/*     */     }
/*     */ 
/*     */     
/* 454 */     if (context.get("nipBankCorrespondentExternalCard") != null) {
/* 455 */       nipBankCorrespondent = context.get("nipBankCorrespondentExternalCard").toString();
/*     */     }
/* 457 */     Map camposVtolStore = ticket.getCamposVtolStore();
/* 458 */     if (camposVtolStore != null && camposVtolStore.size() > 0) {
/* 459 */       Iterator it = camposVtolStore.keySet().iterator();
/* 460 */       int sizeCamposVtol = camposVtolStore.size();
/* 461 */       int contador = 1;
/* 462 */       Map campoSolicitar = ticket.getCamposSolicitar();
/* 463 */       while (it.hasNext()) {
/* 464 */         String key = it.next();
/* 465 */         String valor = camposVtolStore.get(key).toString();
/* 466 */         if ((campoSolicitar != null && campoSolicitar.get(key) != null) || key.equals("COMISION")) {
/* 467 */           valor = evaluarCampoSolicitar(valor, (String)campoSolicitar.get(key), ticket);
/*     */         }
/*     */         
/* 470 */         str.append(valor);
/* 471 */         if (contador < sizeCamposVtol) {
/* 472 */           str.append(fieldsSeparator);
/*     */         }
/* 474 */         contador++;
/*     */       } 
/*     */     } else {
/* 477 */       str.append("REFERENCIA").append(ValuesSeparator);
/* 478 */       str.append(referencePayment);
/* 479 */       if (context.get("bankCorrespondentMessageType")
/* 480 */         .equals("1") || context
/* 481 */         .get("bankCorrespondentMessageType")
/* 482 */         .equals("7")) {
/* 483 */         str.append(fieldsSeparator);
/* 484 */         str.append("MONTO").append(ValuesSeparator);
/* 485 */         str.append(transactionAmount);
/*     */         
/* 487 */         str.append(fieldsSeparator);
/*     */         
/* 489 */         str.append("COMISION").append(ValuesSeparator);
/* 490 */         str.append(amountCommission);
/*     */         
/* 492 */         if (nipBankCorrespondent != null) {
/* 493 */           str.append(fieldsSeparator);
/* 494 */           str.append("TOKENR1").append(ValuesSeparator);
/* 495 */           str.append(nipBankCorrespondent);
/*     */         } 
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/* 501 */     tamanioString = new Integer(str.toString().length());
/*     */     
/* 503 */     return StringUtils.leftPad(tamanioString.toString(), 4, "0") + str.toString();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private String evaluarComision(Context context, String str) {
/* 509 */     String comision = str;
/* 510 */     if (context.get("selectedServiceObject") != null) {
/* 511 */       ServicioCps serv = (ServicioCps)context.get("selectedServiceObject");
/* 512 */       if (serv.getComision() != null && !StringUtils.isEmpty(serv.getComision())) {
/* 513 */         String[] strV = str.split("!");
/* 514 */         comision = strV[0] + "!" + strV[1] + "!" + strV[2] + "!" + serv.getComision().length() + "!" + serv.getComision();
/* 515 */         context.put("commissionServicesPaymentAndExternalCards", serv.getComision());
/*     */       } 
/*     */     } 
/* 518 */     return comision;
/*     */   }
/*     */ 
/*     */   
/*     */   private String evaluarCampoSolicitar(String valor, String campoSolicitar, TicketLiverpool ticket) {
/* 523 */     String regreso = valor;
/*     */     
/* 525 */     String[] strV = valor.split("!");
/* 526 */     if (strV[1].equals("NM")) {
/* 527 */       if (strV[0].trim().equals("COMISION")) {
/* 528 */         campoSolicitar = String.valueOf(ticket.getInfoGuga().getCommission());
/*     */       } else {
/* 530 */         campoSolicitar = (new DecimalNumber(campoSolicitar)).newScale(2).toString();
/*     */       } 
/*     */     }
/* 533 */     regreso = strV[0] + "!" + strV[1] + "!" + strV[2] + "!" + campoSolicitar.length() + "!" + campoSolicitar;
/* 534 */     return regreso;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateBankCorrespondentMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */