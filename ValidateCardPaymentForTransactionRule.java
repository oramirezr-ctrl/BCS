/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.exception.ReadCardPaymentRequiredException;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.PinpadUtil;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.gsa.impl.files.CardPrefixDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolCardPrefix;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolPaymentPlan;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.StringUtilsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.text.SimpleDateFormat;
/*     */ import java.util.Calendar;
/*     */ import java.util.Date;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ValidateCardPaymentForTransactionRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  44 */   public static final Logger logger = Logger.getLogger(ValidateCardPaymentForTransactionRule.class);
/*     */   
/*     */   private static final int AUTHORIZATION_MAX_LENGTH = 6;
/*     */   
/*     */   public static final String ENCODING_8859 = "ISO-8859-1";
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  52 */     (new ContextAssertions(context))
/*  53 */       .mandatory("cardPaymentResponseDto", InputMessageLiverpoolDTO.class)
/*  54 */       .mandatory("entryMethod", EntryMethodData.class)
/*  55 */       .mandatory("storeOptions", StoreLiverpoolOptions.class)
/*  56 */       .mandatory("transaction", TicketLiverpool.class)
/*  57 */       .mandatory("cardPaymentCardType", String.class)
/*  58 */       .optional("cardPrefix", LiverpoolCardPrefix.class);
/*     */     
/*  60 */     OperatorSession session = (OperatorSession)context.get("session");
/*     */     
/*  62 */     InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*  63 */     LiverpoolCardPrefix prefix = (LiverpoolCardPrefix)context.get("cardPrefix");
/*  64 */     EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/*  65 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*  66 */     String cardType = (String)context.get("cardPaymentCardType");
/*  67 */     String originalAuthNum = (String)context.get("originalCardPaymentAuthorization");
/*  68 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */     
/*  70 */     validateExternalPromoPaymentPlan(context);
/*     */     
/*  72 */     context.put("isRefundProsa", Boolean.FALSE);
/*     */     
/*  74 */     if (cardType.equalsIgnoreCase("dilisa") && 
/*  75 */       !storeOptions.isTecleaTarjeta() && 
/*  76 */       EntryMethodData.KYD.is(inputType) && 
/*  77 */       !ticket.getType().is(TransactionSubtype.RETURN) && 
/*  78 */       inputDto.getAccount() != null && inputDto.getAccount().length() == 16 && 
/*  79 */       Integer.parseInt(inputDto.getAccount().substring(1, 2)) >= 3) {
/*  80 */       throw BcBusinessExceptionFactory.create(11168);
/*     */     }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*  87 */     if (EntryMethodData.PPAD.is(inputType)) {
/*  88 */       if (cardType.equalsIgnoreCase("dilisa") && 
/*  89 */         !storeOptions.isDilisaPinpadAllowed())
/*  90 */         throw BcBusinessExceptionFactory.create(11162); 
/*  91 */       if ((cardType.equalsIgnoreCase("bancariaExterna") || cardType
/*  92 */         .equalsIgnoreCase("extranjera") || cardType
/*  93 */         .equalsIgnoreCase("bancariaPropiaSuburbia") || cardType
/*  94 */         .equalsIgnoreCase("bancariaPropia")) && 
/*  95 */         inputDto.getInputMode() != null && inputDto.getInputMode().equals(ConstantsLiverpool.PinpadConstant.PINPAD_MANUAL) && 
/*  96 */         !storeOptions.isTecleaTarjeta())
/*     */       {
/*     */         
/*  99 */         throw BcBusinessExceptionFactory.create(11163);
/*     */       
/*     */       }
/*     */     
/*     */     }
/* 104 */     else if (EntryMethodData.MSR.is(inputType)) {
/* 105 */       if (cardType.equalsIgnoreCase("bancariaExterna") || cardType
/* 106 */         .equalsIgnoreCase("extranjera"))
/* 107 */         throw BcBusinessExceptionFactory.create(11164); 
/* 108 */       if (cardType.equalsIgnoreCase("bancariaPropia"))
/* 109 */         throw BcBusinessExceptionFactory.create(11165); 
/* 110 */       if (cardType.equalsIgnoreCase("bancariaPropiaSuburbia"))
/* 111 */         throw BcBusinessExceptionFactory.create(11139); 
/* 112 */       if (storeOptions.isDilisaNip() && cardType
/* 113 */         .equalsIgnoreCase("dilisa"))
/* 114 */         throw BcBusinessExceptionFactory.create(11475); 
/* 115 */       if (storeOptions.isDilisaNip() && cardType
/* 116 */         .equalsIgnoreCase("dilisaSuburbia")) {
/* 117 */         throw BcBusinessExceptionFactory.create(11476);
/*     */       }
/*     */     }
/* 120 */     else if (EntryMethodData.KYD.is(inputType) && 
/* 121 */       !cardType.equalsIgnoreCase("VALE_SUBURBIA")) {
/*     */ 
/*     */       
/* 124 */       if (inputDto != null && prefix != null && inputDto.getAccount() != null && prefix.getBankLiverpool() != null && ticket != null && ticket
/* 125 */         .getType() != null && ticket.getType().is(TransactionSubtypeLiverpool.RETURN)) {
/* 126 */         String cuenta = inputDto.getAccount();
/* 127 */         int banco = prefix.getBankLiverpool().getId();
/*     */         
/* 129 */         logger.debug("cuenta " + cuenta);
/* 130 */         logger.debug("banco " + banco);
/* 131 */         if ((cuenta.length() != 16 && banco != CardPrefixDAO.BANK_CODE_AMEX.intValue()) || (cuenta
/* 132 */           .length() != 15 && banco == CardPrefixDAO.BANK_CODE_AMEX.intValue())) {
/* 133 */           throw BcBusinessExceptionFactory.create(11140);
/*     */         }
/*     */       } 
/*     */ 
/*     */       
/* 138 */       if (prefix != null && prefix.isDebitCard()) {
/* 139 */         if (ticket.getType().is(TransactionSubtypeLiverpool.RETURN)) {
/* 140 */           boolean isEGlobal = (Util.getAdquiriente(prefix, cardType) == 1);
/* 141 */           boolean isProsa = (Util.getAdquiriente(prefix, cardType) == 2);
/* 142 */           if (isEGlobal && !storeOptions.getDevolucionesEglobalDebito())
/* 143 */             throw BcBusinessExceptionFactory.create(51241); 
/* 144 */           if (isProsa && !storeOptions.getDevolucionesProsaDebito())
/* 145 */             throw BcBusinessExceptionFactory.create(51241); 
/* 146 */           if (!isEGlobal && !isProsa) {
/* 147 */             throw BcBusinessExceptionFactory.create(51241);
/*     */           }
/*     */         } 
/* 150 */       } else if (prefix != null && prefix.isDebitCard() && !storeOptions.isTecleaDebito()) {
/* 151 */         throw BcBusinessExceptionFactory.create(51241);
/*     */       } 
/*     */ 
/*     */ 
/*     */       
/* 156 */       if (!storeOptions.isTecleaTarjeta()) {
/* 157 */         if (cardType.equalsIgnoreCase("bancariaExterna") || cardType
/* 158 */           .equalsIgnoreCase("extranjera"))
/* 159 */           throw BcBusinessExceptionFactory.create(11166); 
/* 160 */         if (cardType.equalsIgnoreCase("bancariaPropia"))
/* 161 */           throw BcBusinessExceptionFactory.create(11167); 
/* 162 */         if (cardType.equalsIgnoreCase("bancariaPropiaSuburbia")) {
/* 163 */           throw BcBusinessExceptionFactory.create(11147);
/*     */         }
/*     */       } 
/*     */ 
/*     */       
/* 168 */       if (cardType.equalsIgnoreCase("bancariaExterna") || cardType
/* 169 */         .equalsIgnoreCase("extranjera") || (cardType
/* 170 */         .equalsIgnoreCase("bancariaPropia") && 
/* 171 */         !context.getBool("trustedClient", false)) || (cardType
/* 172 */         .equalsIgnoreCase("bancariaPropiaSuburbia") && 
/* 173 */         !context.getBool("trustedClient", false))) {
/*     */         
/* 175 */         if (inputDto.getCvv2() == null || inputDto.getCvv2().equals("")) {
/*     */           
/* 177 */           FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("cardPaymentinputCvv", "alphanumeric", "", "labelInputCvvTitle");
/*     */ 
/*     */           
/* 180 */           session.addFieldRequest((FieldRequest)fieldRequest);
/*     */           
/* 182 */           throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */         } 
/*     */ 
/*     */         
/* 186 */         if (cardType.equalsIgnoreCase("bancariaPropiaSuburbia") && (
/* 187 */           !StringUtils.isNumeric(inputDto.getCvv2()) || (inputDto
/* 188 */           .getCvv2().length() != 3 && inputDto.getCvv2().length() != 0))) {
/* 189 */           throw BcBusinessExceptionFactory.create(11094);
/*     */         }
/*     */       } 
/*     */ 
/*     */ 
/*     */       
/* 195 */       if (cardType.equalsIgnoreCase("bancariaExterna") || cardType
/* 196 */         .equalsIgnoreCase("extranjera") || (cardType
/* 197 */         .equalsIgnoreCase("bancariaPropia") && 
/* 198 */         !context.getBool("trustedClient", false)) || (cardType
/* 199 */         .equalsIgnoreCase("bancariaPropiaSuburbia") && 
/* 200 */         !context.getBool("trustedClient", false))) {
/*     */         
/* 202 */         if (inputDto.getExpiredDate() == null || inputDto.getExpiredDate().equals("")) {
/*     */           
/* 204 */           FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("cardPaymentExpirationDate", "alphanumeric", "", "fechaVencimiento");
/*     */ 
/*     */           
/* 207 */           session.addFieldRequest((FieldRequest)fieldRequest);
/*     */           
/* 209 */           throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */         } 
/* 211 */         validateExpirationDate(inputDto.getExpiredDate());
/*     */       } 
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 217 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/* 218 */     boolean isKiosco = Util.isKioskoTerminal(context, terminalDao);
/* 219 */     if (ticket.isEmployeeTransaction() && 
/* 220 */       !ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_DESAYUNO_EMPLEADO) && prefix != null && prefix
/* 221 */       .isCreditCard() && !isKiosco && 
/* 222 */       !cardType.equalsIgnoreCase("bancariaPropia") && 
/* 223 */       !cardType.equalsIgnoreCase("bancariaPropiaSuburbia") && 
/* 224 */       !cardType.equalsIgnoreCase("dilisaSuburbia") && 
/* 225 */       !cardType.equalsIgnoreCase("dilisa") && 
/* 226 */       !cardType.equalsIgnoreCase("VALE_SUBURBIA")) {
/* 227 */       throw BcBusinessExceptionFactory.create(11142);
/*     */     }
/*     */     
/* 230 */     if (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.DISPOSICION_EFECTIVO) && (prefix == null || 
/* 231 */       !prefix.isDebitCard() || (prefix.isDebitCard() && !isPrefijoDisposicionEfectivo(storeOptions, prefix.getPrefix())))) {
/* 232 */       throw BcBusinessExceptionFactory.create(11287);
/*     */     }
/*     */     
/* 235 */     logger.debug("prefix" + prefix + " cardType:" + cardType + "  inputDto:" + inputDto + " inputDto.getInputMode():" + inputDto.getInputMode());
/*     */ 
/*     */     
/* 238 */     if (ticket.getType().is(TransactionSubtypeLiverpool.RETURN) && prefix != null && prefix.isDebitCard()) {
/* 239 */       if (storeOptions.getDevolucionesEglobalDebito() || storeOptions.getDevolucionesProsaDebito()) {
/* 240 */         String fDev = (ticket.getOriginalDate() != null) ? (new SimpleDateFormat("yyyy-MM-dd")).format(ticket.getOriginalDate()) : null;
/* 241 */         if (storeOptions.getDevolucionesEglobalDebito() && Util.getAdquiriente(prefix, cardType) == 1) {
/* 242 */           if ((fDev != null && diasTranscurridosEntreHoyYFecha(fDev) < 0) || diasTranscurridosEntreHoyYFecha(fDev) > 45) {
/* 243 */             throw BcBusinessExceptionFactory.create(11427);
/*     */           }
/* 245 */         } else if (storeOptions.getDevolucionesProsaDebito() && Util.getAdquiriente(prefix, cardType) == 2) {
/* 246 */           int daysAllowedRefundProsa = 45;
/* 247 */           if (storeOptions.getDaysAllowedRefundProsa() != null) {
/* 248 */             daysAllowedRefundProsa = Integer.parseInt(storeOptions.getDaysAllowedRefundProsa());
/*     */           }
/* 250 */           if ((fDev != null && diasTranscurridosEntreHoyYFecha(fDev) < 0) || diasTranscurridosEntreHoyYFecha(fDev) > daysAllowedRefundProsa) {
/* 251 */             throw BcBusinessExceptionFactory.create(11427);
/*     */           }
/* 253 */           if (ticket.getOriginalStoreNumber() == null || ticket.getOriginalTerminal() == null || ticket
/* 254 */             .getOriginalTicketNumber() == null || ticket.getOriginalDate() == null) {
/* 255 */             throw BcBusinessExceptionFactory.create(11473);
/*     */           }
/*     */ 
/*     */           
/* 259 */           context.put("isRefundProsa", Boolean.TRUE);
/*     */         } else {
/* 261 */           throw BcBusinessExceptionFactory.create(51202);
/*     */         } 
/*     */       } else {
/* 264 */         throw BcBusinessExceptionFactory.create(51202);
/*     */       } 
/*     */     }
/*     */     
/* 268 */     if (!EntryMethodData.PPAD.is(inputType) && !storeOptions.isTecleaTarjeta() && (cardType
/* 269 */       .equalsIgnoreCase("bancariaExterna") || cardType
/* 270 */       .equalsIgnoreCase("extranjera") || cardType
/* 271 */       .equalsIgnoreCase("bancariaPropiaSuburbia") || cardType
/* 272 */       .equalsIgnoreCase("bancariaPropia"))) {
/* 273 */       throw BcBusinessExceptionFactory.create(11141).arg(cardType);
/*     */     }
/*     */ 
/*     */     
/* 277 */     if (cardType.equals("bancariaPropia")) {
/* 278 */       String account = inputDto.getAccount();
/* 279 */       if (account != null && account.length() >= 16) {
/* 280 */         String logo = Util.asignarLogoVision(account, true);
/* 281 */         inputDto.setLogo(logo);
/*     */       } 
/*     */       
/* 284 */       context.put("cardPaymentResponseDto", inputDto);
/*     */       
/* 286 */       boolean isEmployeeLPC = context.getBool("isEmployeeLPC", false);
/*     */       
/* 288 */       if (ticket.isEmployeeTransaction() && !isEmployeeLPC && !isKiosco && 
/* 289 */         !ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_DESAYUNO_EMPLEADO)) {
/* 290 */         throw BcBusinessExceptionFactory.create(11096);
/*     */       }
/*     */     } 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 297 */     boolean isProsaDebito = (storeOptions.getDevolucionesProsaDebito() && Util.getAdquiriente(prefix, cardType) == 2 && prefix.isDebitCard());
/*     */     
/* 299 */     boolean isDevoCatExtranjera = false;
/* 300 */     if ("extranjera".equals(cardType) && ticket
/* 301 */       .getRefundCause() != null && ticket
/* 302 */       .getRefundCause().intValue() == 6) {
/* 303 */       isDevoCatExtranjera = Util.isDevoTarjetaExtranjeraAvailable(context);
/*     */     }
/*     */     
/* 306 */     if (ticket.getType().is(TransactionSubtypeLiverpool.RETURN) && !isProsaDebito) {
/*     */       
/* 308 */       if (StringUtils.isBlank(originalAuthNum) && !"dilisa".equals(cardType) && 
/* 309 */         !"dilisaSuburbia".equals(cardType) && 
/* 310 */         !"bancariaPropiaSuburbia".equals(cardType) && 
/* 311 */         !"bancariaPropia".equals(cardType) && 
/* 312 */         !"VALE_SUBURBIA".equals(cardType)) {
/* 313 */         if ((prefix != null && 
/* 314 */           !Util.isAdquirienteValido(Util.getAdquiriente(prefix, cardType), ticket.getStoreCode(), storeOptions.getDevolucionesOnline())) || (isDevoCatExtranjera && context
/* 315 */           .get("isDevRobustAndNoPinPad") != null && context.getBool("isDevRobustAndNoPinPad")))
/* 316 */         { if (ticket.getCDPRefoundAvailable().booleanValue() && inputDto.getOriginalAuthNumber() != null) {
/* 317 */             originalAuthNum = inputDto.getOriginalAuthNumber();
/*     */           } else {
/* 319 */             FieldRequest fieldRequest = new FieldRequest("originalCardPaymentAuthorization", "dataType");
/*     */             
/* 321 */             fieldRequest.putAdditionalInformation("labelTitle", 
/* 322 */                 Messages.get("label.required.labelTitleOriginalAuth"));
/* 323 */             session.addFieldRequest(fieldRequest);
/* 324 */             throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */           }  }
/* 326 */         else { if (prefix == null && isDevoCatExtranjera) {
/* 327 */             logger.debug("No se encontraron prefijos, pero es devolución tarjeta extranjera y la terminal es CAT");
/* 328 */             FieldRequest fieldRequest = new FieldRequest("originalCardPaymentAuthorization", "dataType");
/*     */             
/* 330 */             fieldRequest.putAdditionalInformation("labelTitle", 
/* 331 */                 Messages.get("label.required.labelTitleOriginalAuth"));
/* 332 */             session.addFieldRequest(fieldRequest);
/* 333 */             throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/* 334 */           }  if (prefix == null) {
/*     */             
/* 336 */             logger.debug("No se encontraron prefijos");
/* 337 */             throw BcBusinessExceptionFactory.create(11287);
/*     */           }  }
/*     */       
/*     */       }
/* 341 */       if (originalAuthNum != null) {
/* 342 */         boolean maxLength = (originalAuthNum.length() > 6);
/*     */         
/* 344 */         if (isDevoCatExtranjera) {
/*     */           
/* 346 */           if (!StringUtils.isAlphanumeric(originalAuthNum) || maxLength) {
/* 347 */             throw BcBusinessExceptionFactory.create(51215);
/*     */           
/*     */           }
/*     */         }
/* 351 */         else if (!StringUtils.isNumeric(originalAuthNum) || maxLength) {
/* 352 */           throw BcBusinessExceptionFactory.create(51215);
/*     */         } 
/*     */       } 
/*     */ 
/*     */       
/* 357 */       inputDto.setOriginalAuthNumber(originalAuthNum);
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 362 */     if ((cardType.equals("bancariaPropia") || cardType.equals("dilisa")) && ticket
/* 363 */       .getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MONEDERO_PROMASS) && 
/* 364 */       inputDto != null && inputDto.getIsEmployeeDilisa() != null && inputDto
/* 365 */       .getIsEmployeeDilisa().booleanValue()) {
/* 366 */       throw BcBusinessExceptionFactory.create(11287);
/*     */     }
/*     */     
/* 369 */     if (!ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SERVICES_PAYMENT_AND_EXTERNAL_CARDS) && (
/* 370 */       prefix == null || prefix.isCreditCard()) && (ticket
/* 371 */       .getType().is(TransactionSubtypeLiverpool.PAYMENT_ON_ACCOUNT) || ticket
/* 372 */       .getAdditionalSubType().is(TransactionSubtypeLiverpool.PROMASS_PAYMENT_SEGMENT_CARD) || ticket
/* 373 */       .getAdditionalSubType().is(TransactionSubtypeLiverpool.PROMASS_PAYMENT_TOTAL_CARD))) {
/* 374 */       throw BcBusinessExceptionFactory.create(51213);
/*     */     }
/*     */ 
/*     */     
/* 378 */     if (prefix != null && prefix.isDebitCard() && !isBinesValeraAllowed(storeOptions, prefix, ticket)) {
/* 379 */       throw BcBusinessExceptionFactory.create(11508);
/*     */     }
/*     */     
/* 382 */     if (EntryMethodData.PPAD.is(inputType)) {
/* 383 */       validateInputPPAD(context, inputDto, storeOptions, prefix, cardType);
/*     */     }
/*     */ 
/*     */ 
/*     */     
/* 388 */     boolean isMobileTerminal = Util.isMobileTerminal(context, terminalDao);
/* 389 */     boolean isterminalWeb = Util.isWebTerminal(context, terminalDao);
/*     */ 
/*     */     
/* 392 */     boolean isInputModeCAT = (inputType != null && storeOptions != null && storeOptions.isTecleaTarjeta() && (EntryMethodData.KYD.is(inputType) || EntryMethodData.SCNR.is(inputType)));
/* 393 */     logger.debug("isMobileTerminal:" + isMobileTerminal + " isterminalWeb:" + isterminalWeb + " isInputModeCAT:" + isInputModeCAT);
/* 394 */     if (!isInputModeCAT && !isMobileTerminal && !isterminalWeb && prefix != null && cardType != null && 
/* 395 */       !isBinContactlessAllowed(storeOptions, prefix, inputDto, cardType)) {
/* 396 */       throw BcBusinessExceptionFactory.create(11519);
/*     */     }
/*     */ 
/*     */     
/* 400 */     logger.debug("inputDto.getInputMode():" + inputDto.getInputMode() + " cardType:" + cardType);
/*     */     
/* 402 */     if (cardType != null && inputDto != null && inputDto.getInputMode() != null) {
/* 403 */       boolean validateAmount = validateInputDevice(storeOptions, inputDto);
/* 404 */       int bankType = Util.getAdquiriente(prefix, cardType);
/* 405 */       if (inputDto.getInputMode().equals(ConstantsLiverpool.PinpadConstant.CONTACTLESS)) {
/* 406 */         if (cardType.equals("bancariaPropia") || cardType.equals("bancariaPropiaSuburbia")) {
/* 407 */           if (!ticket.getType().is(TransactionSubtypeLiverpool.SALE)) {
/* 408 */             throw BcBusinessExceptionFactory.create(11511);
/*     */           }
/* 410 */           if (validateAmount) {
/* 411 */             validatePaymentLimits(context, storeOptions.getMinAllowedAmountContactLessLPC(), storeOptions.getMaxAllowedAmountContactLessLPC());
/*     */           }
/* 413 */         } else if (cardType.equals("extranjera") && validateAmount) {
/* 414 */           validatePaymentLimits(context, storeOptions.getMinAllowedAmountContactLessEGlobal(), storeOptions.getMaxAllowedAmountContactLessEGlobal());
/* 415 */         } else if (cardType.equals("bancariaExterna") && validateAmount) {
/* 416 */           logger.debug("adquiriente: " + bankType);
/* 417 */           switch (bankType) {
/*     */             case 1:
/* 419 */               validatePaymentLimits(context, storeOptions.getMinAllowedAmountContactLessEGlobal(), storeOptions.getMaxAllowedAmountContactLessEGlobal());
/*     */               break;
/*     */             case 2:
/* 422 */               validatePaymentLimits(context, storeOptions.getMinAllowedAmountContactLessProsa(), storeOptions.getMaxAllowedAmountContactLessProsa());
/*     */               break;
/*     */             case 3:
/* 425 */               validatePaymentLimits(context, storeOptions.getMinAllowedAmountContactLessAmex(), storeOptions.getMaxAllowedAmountContactLessAmex());
/*     */               break;
/*     */           } 
/*     */         } 
/* 429 */       } else if (inputDto.getInputMode().equals(ConstantsLiverpool.PinpadConstant.MSR_CONTACTLESS) && bankType == 3) {
/* 430 */         validatePaymentLimits(context, storeOptions.getMinAllowedAmountContactLessMSRAmex(), storeOptions.getMaxAllowedAmountContactLessMSRAmex());
/*     */       } 
/*     */     } 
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
/* 452 */     boolean isAmex = (Util.getAdquiriente(prefix, cardType) == 3);
/*     */     
/* 454 */     boolean isLPC = (cardType.equalsIgnoreCase("bancariaPropia") || cardType.equalsIgnoreCase("bancariaPropiaSuburbia"));
/* 455 */     if (!isMobileTerminal && !isterminalWeb && !isInputModeCAT)
/*     */     {
/*     */ 
/*     */ 
/*     */       
/* 460 */       if (!isAmex && !isLPC) {
/* 461 */         PinpadUtil.validate9F6E(context);
/*     */       }
/*     */     }
/*     */     
/* 465 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void validatePaymentLimits(Context context, String minAllowedAmountContactLess, String maxAllowedAmountContactLess) {
/* 474 */     logger.debug("minAllowedAmountContactLess is decimal " + StringUtilsLiverpool.isDecimal(minAllowedAmountContactLess));
/* 475 */     logger.debug("maxAllowedAmountContactLess is decimal " + StringUtilsLiverpool.isDecimal(maxAllowedAmountContactLess));
/* 476 */     if (context.get("paymentAmount") != null && minAllowedAmountContactLess != null && 
/* 477 */       StringUtilsLiverpool.isDecimal(minAllowedAmountContactLess) && maxAllowedAmountContactLess != null && 
/* 478 */       StringUtilsLiverpool.isDecimal(maxAllowedAmountContactLess)) {
/* 479 */       DecimalNumber paymentAmount = (DecimalNumber)context.get("paymentAmount");
/* 480 */       DecimalNumber minAllowed = new DecimalNumber(minAllowedAmountContactLess);
/* 481 */       DecimalNumber maxAllowed = new DecimalNumber(maxAllowedAmountContactLess);
/* 482 */       if (paymentAmount.less(minAllowed) || paymentAmount.greater(maxAllowed)) {
/* 483 */         throw BcBusinessExceptionFactory.create(11510);
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private void validateInputPPAD(Context context, InputMessageLiverpoolDTO inputDto, StoreLiverpoolOptions storeOptions, LiverpoolCardPrefix prefix, String cardType) {
/* 491 */     if (inputDto != null && inputDto.getTokensBinExcepcion() == null && inputDto.getTrack2BinExcepcion() == null && inputDto
/* 492 */       .getTokens() == null && inputDto.getTrack1() == null && inputDto.getTrack2() == null) {
/*     */       
/* 494 */       boolean isDebitCard = (prefix != null && prefix.isDebitCard());
/*     */ 
/*     */ 
/*     */       
/* 498 */       if (!isDebitCard && storeOptions != null && storeOptions.getBanksConfigurations() != null && 
/* 499 */         !storeOptions.getBanksConfigurations().equals("")) {
/*     */         
/* 501 */         String bankDescDilisa = "";
/*     */         
/* 503 */         String bankDescExterna = "";
/*     */ 
/*     */         
/* 506 */         String[] banksConfiguration = storeOptions.getBanksConfigurations().split(";");
/*     */         
/* 508 */         if (banksConfiguration.length > 0) {
/* 509 */           for (int i = 0; i < banksConfiguration.length; i++) {
/*     */             
/* 511 */             String[] bankConf = banksConfiguration[i].split("=");
/*     */             
/* 513 */             if (bankConf.length > 1) {
/*     */               
/* 515 */               Integer bankCode = new Integer(0);
/*     */               
/* 517 */               if (!StringUtils.isEmpty(bankConf[0]) && StringUtils.isNumeric(bankConf[0])) {
/* 518 */                 bankCode = Integer.valueOf(bankConf[0]);
/*     */               }
/*     */               
/* 521 */               String bankDesc = bankConf[1];
/*     */ 
/*     */               
/* 524 */               if (prefix != null && prefix.getBankLiverpool() != null && bankCode
/* 525 */                 .intValue() == prefix.getBankLiverpool().getId()) {
/* 526 */                 context.put("bankcode", bankCode);
/* 527 */                 context.put("bank", bankDesc);
/* 528 */                 throw new ReadCardPaymentRequiredException(context);
/*     */               } 
/*     */               
/* 531 */               if (storeOptions.getBankCodeDilisa() != null && 
/* 532 */                 Integer.valueOf(storeOptions.getBankCodeDilisa()).equals(bankCode)) {
/* 533 */                 bankDescDilisa = bankDesc;
/*     */               }
/*     */               
/* 536 */               if (bankCode.intValue() == 0) {
/* 537 */                 bankDescExterna = bankDesc;
/*     */               }
/*     */             } 
/*     */           } 
/*     */         }
/*     */ 
/*     */         
/* 544 */         if (cardType.equalsIgnoreCase("dilisa")) {
/* 545 */           context.put("bankcode", storeOptions.getBankCodeDilisa());
/* 546 */           context.put("bank", bankDescDilisa);
/* 547 */         } else if (cardType.equalsIgnoreCase("bancariaExterna") || cardType
/* 548 */           .equalsIgnoreCase("extranjera")) {
/*     */           
/* 550 */           Integer bankCode = new Integer(0);
/*     */           
/* 552 */           if (prefix != null) {
/* 553 */             bankCode = new Integer(prefix.getType());
/*     */           }
/*     */           
/* 556 */           context.put("bankcode", bankCode);
/* 557 */           context.put("bank", bankDescExterna);
/*     */         } 
/*     */       } 
/*     */       
/* 561 */       throw new ReadCardPaymentRequiredException(context);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void validateExternalPromoPaymentPlan(Context context) {
/* 570 */     OperatorSession session = (OperatorSession)context.get("session");
/*     */     
/* 572 */     if (context.getBool("isExternalPromoPaymentPlan", false) && session != null) {
/*     */       
/*     */       try {
/* 575 */         (new ContextAssertions(context)).mandatory("cardPaymentPlanId", String.class);
/* 576 */       } catch (Exception e) {
/* 577 */         session.addFieldRequest(new FieldRequest("cardPaymentPlanId", "alphanumeric"));
/*     */         
/* 579 */         throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */       } 
/*     */       
/*     */       try {
/* 583 */         (new ContextAssertions(context)).mandatory("cardPaymentInstallments", String.class);
/* 584 */       } catch (Exception e) {
/* 585 */         session.addFieldRequest(new FieldRequest("cardPaymentInstallments", "alphanumeric"));
/*     */         
/* 587 */         throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */       } 
/*     */       
/* 590 */       LiverpoolPaymentPlan liverpoolPaymentPlan = new LiverpoolPaymentPlan();
/* 591 */       liverpoolPaymentPlan.setIsPromoPlan(Boolean.TRUE);
/* 592 */       Integer planId = Integer.valueOf((String)context.get("cardPaymentPlanId"));
/* 593 */       liverpoolPaymentPlan.setPlanId(planId);
/*     */       
/* 595 */       Integer selectedInstallments = Integer.valueOf((String)context.get("cardPaymentInstallments"));
/* 596 */       liverpoolPaymentPlan.setSelectedInstallments(selectedInstallments);
/* 597 */       context.put("cardPaymentPlan", liverpoolPaymentPlan);
/*     */       
/* 599 */       if (context.get("cardPaymentResponseDto") != null) {
/*     */         
/* 601 */         InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/* 602 */         logger.debug("soy el plan: " + planId);
/* 603 */         inputDto.setPlan(planId.toString());
/* 604 */         inputDto.setInstallments(selectedInstallments);
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void validateExpirationDate(String expirationDate) {
/* 615 */     if (expirationDate != null) {
/* 616 */       if (expirationDate.length() == 4 && StringUtils.isNumeric(expirationDate)) {
/* 617 */         Integer year = new Integer(StringUtils.left(expirationDate, 2));
/* 618 */         Integer month = new Integer(StringUtils.right(expirationDate, 2));
/*     */         
/* 620 */         if (month.intValue() >= 1 && month.intValue() <= 12) {
/* 621 */           if (!validateExpirationDate(year, month)) {
/* 622 */             throw BcBusinessExceptionFactory.create(11106);
/*     */           }
/*     */         } else {
/* 625 */           throw BcBusinessExceptionFactory.create(10169);
/*     */         } 
/*     */       } else {
/* 628 */         throw BcBusinessExceptionFactory.create(10169);
/*     */       } 
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private boolean validateExpirationDate(Integer year, Integer month) {
/* 638 */     Calendar calendar = Calendar.getInstance();
/* 639 */     int currYear = (new Integer(StringUtils.right(String.valueOf(calendar.get(1)), 2))).intValue();
/* 640 */     int currMonth = calendar.get(2) + 1;
/*     */     
/* 642 */     int cardYear = year.intValue();
/*     */     
/* 644 */     if (cardYear == currYear)
/* 645 */       return (month.intValue() >= currMonth); 
/* 646 */     if (cardYear > currYear) {
/* 647 */       return true;
/*     */     }
/* 649 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   private boolean isPrefijoDisposicionEfectivo(StoreLiverpoolOptions storeOptions, String prefijo) {
/* 654 */     boolean prefijoDisposicionEfectivo = false;
/*     */     
/* 656 */     if (storeOptions.getBinesDisposicion() != null) {
/* 657 */       String[] bines = storeOptions.getBinesDisposicion().split(",");
/* 658 */       for (int i = 0; i < bines.length; i++) {
/* 659 */         if (prefijo.startsWith(bines[i])) {
/* 660 */           prefijoDisposicionEfectivo = true;
/*     */           
/*     */           break;
/*     */         } 
/*     */       } 
/*     */     } 
/* 666 */     return prefijoDisposicionEfectivo;
/*     */   }
/*     */ 
/*     */   
/*     */   private int diasTranscurridosEntreHoyYFecha(String fDev) {
/*     */     try {
/* 672 */       SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
/* 673 */       String hoy = (new SimpleDateFormat("yyyy-MM-dd")).format(new Date());
/* 674 */       Date fechaInicial = dateFormat.parse(fDev);
/* 675 */       Date fechaFinal = dateFormat.parse(hoy);
/* 676 */       int dias = (int)((fechaFinal.getTime() - fechaInicial.getTime()) / 86400000L);
/* 677 */       return dias;
/* 678 */     } catch (Exception e) {
/* 679 */       return -1;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   private boolean isBinesValeraAllowed(StoreLiverpoolOptions storeOptions, LiverpoolCardPrefix prefix, TicketLiverpool ticket) {
/* 685 */     if (ticket != null && ticket.getType() != null && !ticket.getType().is(TransactionSubtypeLiverpool.PAYMENT_ON_ACCOUNT) && 
/* 686 */       !ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.PAYMENT_TOTAL_CARD)) {
/* 687 */       logger.debug("isBinesValeraAllowed: TRUE, ticket.getType():" + ticket.getType());
/* 688 */       return true;
/*     */     } 
/*     */     
/* 691 */     String[] binesValeras = (storeOptions.getBinesValeras() != null) ? storeOptions.getBinesValeras().split(",") : null;
/* 692 */     if (binesValeras != null) {
/* 693 */       for (int i = 0; i < binesValeras.length; i++) {
/*     */ 
/*     */         
/* 696 */         logger.debug("binesValeras[" + i + "]" + binesValeras[i] + " (prefix.getPrefix():" + prefix.getPrefix());
/* 697 */         if (prefix.getPrefix().startsWith(binesValeras[i])) {
/* 698 */           logger.debug("isBinesValeraAllowed: FALSE");
/* 699 */           return false;
/*     */         } 
/*     */       } 
/*     */     }
/*     */     
/* 704 */     logger.debug("isBinesValeraAllowed: TRUE");
/* 705 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private boolean isBinContactlessAllowed(StoreLiverpoolOptions storeOptions, LiverpoolCardPrefix prefix, InputMessageLiverpoolDTO inputDto, String cardType) {
/* 711 */     logger.debug("## isBinContactlessAllowed ##");
/* 712 */     if (inputDto != null && inputDto.getInputMode() != null) {
/* 713 */       logger.debug("inputDto.getInputMode().equals(PinpadConstant.CONTACTLESS): " + inputDto.getInputMode().equals(ConstantsLiverpool.PinpadConstant.CONTACTLESS));
/*     */     } else {
/* 715 */       logger.debug("inputDto: null");
/*     */     } 
/* 717 */     if (inputDto != null && inputDto.getInputMode() != null && !inputDto.getInputMode().equals(ConstantsLiverpool.PinpadConstant.CONTACTLESS)) {
/* 718 */       return true;
/*     */     }
/*     */     
/* 721 */     boolean isBinContactLessProsaEnabled = storeOptions.isBinContactLessProsaEnabled();
/* 722 */     boolean isBinContactLessAmexEnabled = storeOptions.isBinContactLessAmexEnabled();
/* 723 */     boolean isBinContactLessEglobalEnabled = storeOptions.isBinContactLessEglobalEnabled();
/* 724 */     boolean isBinContactLessLPCEnabled = storeOptions.isBinContactLessLPCEnabled();
/*     */     
/* 726 */     boolean isEGlobal = (Util.getAdquiriente(prefix, cardType) == 1);
/* 727 */     boolean isProsa = (Util.getAdquiriente(prefix, cardType) == 2);
/* 728 */     boolean isAmex = (Util.getAdquiriente(prefix, cardType) == 3);
/*     */ 
/*     */     
/* 731 */     boolean isLPC = (cardType.equalsIgnoreCase("bancariaPropia") || cardType.equalsIgnoreCase("bancariaPropiaSuburbia"));
/*     */     
/* 733 */     logger.debug("EST-1599 isEGlobal:" + isEGlobal);
/* 734 */     logger.debug("EST-1599 isBinContactLessEglobalEnabled:" + isBinContactLessEglobalEnabled);
/* 735 */     logger.debug("EST-1599 isAmex:" + isAmex);
/* 736 */     logger.debug("EST-1599 isBinContactLessAmexEnabled:" + isBinContactLessAmexEnabled);
/* 737 */     logger.debug("EST-1599 isProsa:" + isProsa);
/* 738 */     logger.debug("EST-1599 isBinContactLessProsaEnabled:" + isBinContactLessProsaEnabled);
/* 739 */     logger.debug("EST-1599 isLPC:" + isLPC);
/* 740 */     logger.debug("EST-1599 isBinContactLessLPCEnabled:" + isBinContactLessLPCEnabled);
/* 741 */     logger.debug("EST-1599 Adquiriente:" + Util.getAdquiriente(prefix, cardType));
/*     */     
/* 743 */     if ((isEGlobal && !isBinContactLessEglobalEnabled) || (isAmex && !isBinContactLessAmexEnabled) || (isProsa && !isBinContactLessProsaEnabled) || (isLPC && !isBinContactLessLPCEnabled))
/*     */     {
/* 745 */       return false;
/*     */     }
/*     */     
/* 748 */     return true;
/*     */   }
/*     */   
/*     */   private boolean validateInputDevice(StoreLiverpoolOptions storeOption, InputMessageLiverpoolDTO inputDto) {
/* 752 */     boolean validateAmount = true;
/* 753 */     logger.debug("storeOption allowed devices " + storeOption.getAllowedContactLessDevices());
/* 754 */     logger.debug("inputDTO input device " + inputDto.getInputDevice());
/* 755 */     if (storeOption.getAllowedContactLessDevices() != null && inputDto.getInputDevice() != null) {
/* 756 */       String[] devices = storeOption.getAllowedContactLessDevices().split(",");
/* 757 */       for (int i = 0; i < devices.length; i++) {
/* 758 */         if (devices[i].trim().equals(inputDto.getInputDevice().trim())) {
/* 759 */           validateAmount = false;
/*     */           
/*     */           break;
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 766 */     return validateAmount;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateCardPaymentForTransactionRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */