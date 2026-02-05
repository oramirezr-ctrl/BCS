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
/*     */ import com.synthesis.bridge.bcore.entities.StoreOptions;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.operations.exceptions.BcBusinessException;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.operations.payments.AddCardPaymentLiverpoolOperation;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.operations.payments.AddEWalletPaymentOperation;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.representations.EntryMethodLiverpoolData;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.math.BigInteger;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ValidateDilisaRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  39 */   private static final Logger logger = Logger.getLogger(ValidateDilisaRule.class);
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  43 */     (new ContextAssertions(context))
/*  44 */       .optional("cardPaymentResponseDto", InputMessageLiverpoolDTO.class)
/*  45 */       .optional("session", OperatorSession.class)
/*  46 */       .optional("transaction", TicketLiverpool.class)
/*  47 */       .optional("storeOptions", StoreOptions.class)
/*  48 */       .optional("consulting", Boolean.class)
/*  49 */       .optional("isValidateAccountEmployee", Boolean.class);
/*     */ 
/*     */     
/*  52 */     InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*     */     
/*  54 */     String cardType = (String)context.get("cardPaymentCardType");
/*  55 */     logger.debug("ValidateDilisaRule-cardType:" + cardType);
/*  56 */     if (cardType != null && (cardType.equals("bancariaPropiaSuburbia") || cardType
/*  57 */       .equals("dilisaSuburbia") || cardType
/*  58 */       .equals("VALE_SUBURBIA"))) {
/*  59 */       return null;
/*     */     }
/*     */ 
/*     */     
/*  63 */     boolean isAddcardoperation = (context.get("thisOperation") != null && context.get("thisOperation").equals(AddCardPaymentLiverpoolOperation.class.getName()));
/*     */     
/*  65 */     boolean isValidateAccountEmployee = context.getBool("isValidateAccountEmployee", false);
/*  66 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*  67 */     boolean isKiosco = Util.isKioskoTerminal(context, terminalDao);
/*  68 */     if (inputDto != null && !isAddcardoperation && !isValidateAccountEmployee && 
/*  69 */       StringUtils.isNotEmpty(Util.getMonederoRobustecido(inputDto.getTrack1(), inputDto.getTrack2())) && !isKiosco)
/*     */     {
/*     */       
/*  72 */       throw BcBusinessExceptionFactory.create(11138);
/*     */     }
/*     */     
/*  75 */     cardType = (String)context.get("cardPaymentCardType", "dilisa");
/*  76 */     TransactionSubtype subtype = (TransactionSubtype)context.get("transactionSubtype");
/*  77 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/*     */     
/*  79 */     StoreLiverpoolOptions slo = (StoreLiverpoolOptions)context.get("storeOptions");
/*  80 */     String account = context.getString("account");
/*     */     
/*  82 */     if (account != null && inputDto == null && context
/*  83 */       .get("entryMethod") == null && !slo.isTecleaTarjeta()) {
/*  84 */       throw BcBusinessExceptionFactory.create(11163);
/*     */     }
/*     */     
/*  87 */     if (account != null) {
/*  88 */       if (account.length() != slo.getAccountLengthCard())
/*  89 */       { validateDilisa(context, inputDto, cardType); }
/*     */       
/*  91 */       else if (account.length() != 36)
/*  92 */       { account = (account.length() == slo.getAccountLengthCard()) ? account.substring(15, 31) : account;
/*  93 */         context.put("account", account); }
/*  94 */       else { if (subtype != null && subtype.is(TransactionSubtypeLiverpool.SALE_MONEDERO) && account.length() != slo.getAccountLengthWallet()) {
/*  95 */           throw BcBusinessExceptionFactory.create(51051);
/*     */         }
/*  97 */         throw BcBusinessExceptionFactory.create(11509); }
/*     */     
/*     */     }
/*     */ 
/*     */     
/* 102 */     context.put("cardPaymentCardType", cardType);
/*     */     
/* 104 */     if (cardType != null && cardType.equals("monedero")) {
/* 105 */       context.put("cardPaymentCardType", "dilisa");
/*     */     }
/*     */     
/* 108 */     if (inputDto != null) {
/* 109 */       context.put("cardDilisaLogo", inputDto.getLogo());
/*     */     }
/*     */     
/* 112 */     context.put("cardPaymentResponseDto", inputDto);
/* 113 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void validateDilisa(Context context, InputMessageLiverpoolDTO inputDto, String cardType) {
/*     */     boolean isEmployee;
/* 122 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */     
/* 124 */     OperatorSession session = (OperatorSession)context.get("session");
/*     */     
/* 126 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */     
/* 128 */     boolean isConsulting = context.getBool("consulting", false);
/*     */     
/* 130 */     boolean isValidateAccountEmployee = context.getBool("isValidateAccountEmployee", false);
/*     */     
/* 132 */     boolean isValidateAccountMonedero = context.getBool("isValidateAccountMonedero", false);
/*     */     
/* 134 */     Boolean isAbono = context.getBoolean("isAbonoPromo", Boolean.FALSE);
/*     */     
/* 136 */     TransactionSubtype subtype = (TransactionSubtype)context.get("transactionSubtype");
/*     */     
/* 138 */     boolean isTraspaso = false;
/* 139 */     if (ticket != null && ticket.getAdditionalSubType() != null && (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MONEDERO) || ticket
/* 140 */       .getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MONEDERO_PROMASS)) && 
/* 141 */       StringUtils.isNotEmpty(ticket.getMonederoElectronicoEmision())) {
/* 142 */       isTraspaso = true;
/*     */     }
/*     */     
/* 145 */     String account = null;
/*     */     
/* 147 */     Integer accountType = null;
/*     */     
/* 149 */     String cvv2 = null;
/*     */     
/* 151 */     if (inputDto != null) {
/* 152 */       if (StringUtils.isNotEmpty(inputDto.getAccount())) {
/* 153 */         account = inputDto.getAccount();
/*     */       }
/* 155 */       cvv2 = inputDto.getCvv2();
/*     */     } 
/*     */     
/* 158 */     if (account != null && account.length() == 6 && cardType != null && (
/* 159 */       cardType.equals("dilisa") || cardType.equals("dilisaSuburbia") || cardType
/* 160 */       .equals("bancariaPropia") || cardType
/* 161 */       .equals("bancariaPropiaSuburbia"))) {
/*     */       return;
/*     */     }
/*     */     
/* 165 */     TransactionSubtype transactionType = null;
/*     */     
/* 167 */     if (ticket != null) {
/* 168 */       transactionType = ticket.getType();
/* 169 */     } else if (isConsulting) {
/* 170 */       transactionType = TransactionSubtypeLiverpool.CONSULTATION;
/* 171 */       context.put("account", account);
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 176 */     boolean isAbonoPorDevolucion = (isValidateAccountMonedero && transactionType != null && transactionType.is(TransactionSubtypeLiverpool.RETURN));
/*     */ 
/*     */     
/* 179 */     boolean isVtaMonedero = (subtype != null && subtype.is(TransactionSubtypeLiverpool.SALE_MONEDERO));
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 184 */     boolean isPaymentAccount = (subtype != null && (subtype.is(TransactionSubtypeLiverpool.PAYMENT_ON_ACCOUNT) || subtype.is(TransactionSubtypeLiverpool.PAYMENT_TOTAL_CARD) || subtype.is(TransactionSubtypeLiverpool.PAYMENT_SEGMENT_CARD)));
/*     */     
/* 186 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/* 187 */     boolean isKiosco = Util.isKioskoTerminal(context, terminalDao);
/*     */ 
/*     */     
/* 190 */     boolean isDisposicionEfectivo = (subtype != null && subtype.is(TransactionSubtypeLiverpool.DISPOSICION_EFECTIVO));
/*     */ 
/*     */ 
/*     */     
/* 194 */     boolean isPromassEmployee = false;
/*     */     
/* 196 */     boolean isTemporaryEmployee = false;
/*     */     
/* 198 */     boolean isDesayunoEmpleado = false;
/*     */ 
/*     */     
/* 201 */     boolean isAddcardoperation = (context.get("thisOperation") != null && context.get("thisOperation").equals(AddCardPaymentLiverpoolOperation.class.getName()));
/*     */     
/* 203 */     boolean isEwalletcardoperation = (context.get("thisOperation") != null && context.get("thisOperation").equals(AddEWalletPaymentOperation.class.getName()));
/* 204 */     boolean ignoreEmployeeValidation = (isKiosco && (isAddcardoperation || isEwalletcardoperation));
/*     */     
/* 206 */     if (account == null) {
/*     */       try {
/* 208 */         (new ContextAssertions(context)).mandatory("account", String.class);
/* 209 */       } catch (Exception e) {
/*     */         
/* 211 */         FieldRequest fieldRequest = new FieldRequest("account", "dataType");
/*     */         
/* 213 */         if (isValidateAccountMonedero) {
/* 214 */           throw BcBusinessExceptionFactory.create(11099);
/*     */         }
/*     */         
/* 217 */         if (session != null) {
/* 218 */           session.addFieldRequest(fieldRequest);
/* 219 */           throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */         } 
/* 221 */         List fieldRequests = new ArrayList();
/* 222 */         fieldRequests.add(fieldRequest);
/* 223 */         throw new BcAdditionalDataRequiredException(fieldRequests);
/*     */       } 
/*     */       
/* 226 */       account = (String)context.get("account");
/*     */     } 
/*     */     
/*     */     try {
/* 230 */       (new ContextAssertions(context)).mandatory("entryMethod", EntryMethodData.class);
/* 231 */     } catch (Exception e) {
/* 232 */       if (session != null) {
/* 233 */         session.addFieldRequest(new FieldRequest("entryMethod", "dataType"));
/* 234 */         throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */       } 
/* 236 */       List fieldRequests = new ArrayList();
/* 237 */       fieldRequests.add(new FieldRequest("entryMethod", "dataType"));
/* 238 */       throw new BcAdditionalDataRequiredException(fieldRequests);
/*     */     } 
/*     */ 
/*     */     
/* 242 */     EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/*     */     
/* 244 */     if (ticket != null) {
/* 245 */       isEmployee = ticket.isEmployeeTransaction();
/* 246 */       isDesayunoEmpleado = ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_DESAYUNO_EMPLEADO);
/*     */     } else {
/*     */       
/* 249 */       isEmployee = context.getBoolean("trxEmployee", Boolean.FALSE).booleanValue();
/*     */       
/* 251 */       if (subtype != null) {
/*     */         
/* 253 */         isDesayunoEmpleado = subtype.is(TransactionSubtypeLiverpool.SALE_DESAYUNO_EMPLEADO);
/*     */ 
/*     */ 
/*     */         
/* 257 */         if (subtype.equals(TransactionSubtypeLiverpool.DISPOSICION_EFECTIVO)) {
/* 258 */           isEmployee = true;
/*     */         }
/*     */         
/* 261 */         if (subtype.equals(TransactionSubtypeLiverpool.SALE_PROMASS_EMPLEADO)) {
/* 262 */           isPromassEmployee = true;
/* 263 */           isEmployee = false;
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 268 */     int accountLength = account.trim().length();
/*     */     
/* 270 */     if (!storeOptions.isLaboratoryStore() && inputType.is(EntryMethodData.SCNR) && accountLength > 8 && accountLength != 16 && accountLength != 23 && isEmployee) {
/*     */       
/* 272 */       if (ticket != null && ticket.getEmployee() != null && ticket.getEmployee().getAccount() != null && 
/* 273 */         !account.equals(ticket.getEmployee().getAccount())) {
/* 274 */         throw BcBusinessExceptionFactory.create(11090);
/*     */       }
/* 276 */       throw BcBusinessExceptionFactory.create(11089);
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
/* 287 */     if (inputType.is(EntryMethodData.SCNR) && 
/* 288 */       !storeOptions.isTienda4DigitosVale1erDia() && accountLength == 23) {
/* 289 */       throw BcBusinessExceptionFactory.create(11668);
/*     */     }
/*     */     
/* 292 */     if (inputType.is(EntryMethodData.SCNR) && (accountLength == 22 || accountLength == 23 || accountLength == 24))
/*     */     {
/* 294 */       if (storeOptions.isDiscountDilisa()) {
/* 295 */         logger.debug("Dilisa activado");
/*     */ 
/*     */         
/* 298 */         boolean validTrx = (transactionType != null && (transactionType.is(TransactionSubtypeLiverpool.SALE) || transactionType.is(TransactionSubtypeLiverpool.PAYMENT_ON_ACCOUNT)));
/* 299 */         if (isEmployee || validTrx) {
/*     */           
/* 301 */           inputDto.setDilisaVoucher(true);
/*     */ 
/*     */           
/* 304 */           inputDto.setDilisaVoucherAccount(account);
/*     */ 
/*     */ 
/*     */           
/* 308 */           account = Util.getDilisaVoucher(account);
/* 309 */           logger.debug("account: " + account);
/* 310 */           accountLength = account.trim().length();
/* 311 */           inputDto.setAccount(account);
/* 312 */           inputDto.setCvv2("");
/*     */         } 
/*     */       } 
/*     */     }
/*     */ 
/*     */ 
/*     */     
/* 319 */     inputDto.setNewDilisa(Util.validateNewDilisaAccount(account));
/* 320 */     boolean isBinDilisa = Util.isBinMonederoDilisa(account, storeOptions.getBinesMonederoDilisas());
/*     */     
/* 322 */     if (accountLength == 11) {
/*     */ 
/*     */       
/* 325 */       account = StringUtils.leftPad(account, 12, "0");
/* 326 */       accountLength = 12;
/* 327 */     } else if (accountLength == 15) {
/*     */ 
/*     */       
/* 330 */       account = StringUtils.leftPad(account, 16, "0");
/* 331 */       accountLength = 16;
/*     */     } 
/*     */     
/* 334 */     if (isEmployee) {
/*     */ 
/*     */ 
/*     */       
/* 338 */       if (!isValidateAccountEmployee && inputType.is(EntryMethodData.SCNR) && (accountLength != 16 || accountLength != 15 || accountLength != 12 || accountLength != 11 || accountLength != 8) && context
/*     */ 
/*     */         
/* 341 */         .get("transactionSubtype") != null && 
/*     */         
/* 343 */         !((TransactionSubtypeLiverpool)context.get("transactionSubtype")).is(TransactionSubtypeLiverpool.DISPOSICION_EFECTIVO)) {
/* 344 */         throw BcBusinessExceptionFactory.create(11091);
/*     */       }
/*     */ 
/*     */       
/* 348 */       if (!isDesayunoEmpleado && !ignoreEmployeeValidation) {
/*     */ 
/*     */         
/* 351 */         if (cardType != null && !cardType.equals("bancariaPropia") && 
/* 352 */           !cardType.equals("monedero") && !cardType.equals("dilisa")) {
/* 353 */           throw BcBusinessExceptionFactory.create(11096);
/*     */         }
/* 355 */         if (ticket != null && ticket.getEmployee() != null && 
/* 356 */           !account.equals(ticket.getEmployee().getAccount()) && (
/* 357 */           isTemporaryEmployee || (ticket != null && ticket.getEmployee() != null && ticket
/* 358 */           .getEmployee().isTemporaryEmployee())) && 
/* 359 */           !inputType.is(EntryMethodLiverpoolData.FINGERPRINT))
/*     */         {
/* 361 */           throw BcBusinessExceptionFactory.create(11092);
/*     */         }
/*     */       } 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */       
/* 369 */       if (accountLength <= 8) {
/*     */         
/* 371 */         inputDto.setLogo(Util.asignarLogoLiverpool(account, transactionType, isEmployee));
/* 372 */         boolean esEmpleadoPlanta = Util.esEmpleadoPlanta(inputDto.getLogo());
/* 373 */         boolean validaDigitoAlterno = storeOptions.isDigitAlternateAllowed();
/* 374 */         logger.debug("account: " + account + " validaDigitoAlterno: " + validaDigitoAlterno + " esEmpleadoPlanta: " + esEmpleadoPlanta + " Util.validarCodigoLiverpool(): " + 
/*     */ 
/*     */             
/* 377 */             Util.validarCodigoLiverpool(account, validaDigitoAlterno));
/* 378 */         if (accountLength == 8 && Util.validarCodigoLiverpool(account, validaDigitoAlterno) && esEmpleadoPlanta) {
/*     */ 
/*     */           
/* 381 */           accountType = ConstantsLiverpool.AccountType.DILISA;
/* 382 */           context.put("employeeAccountType", accountType);
/* 383 */         } else if (Util.validarDigito4(account)) {
/* 384 */           logger.debug("Es true en validarDigito4");
/*     */ 
/*     */           
/* 387 */           isTemporaryEmployee = true;
/*     */           
/* 389 */           context.put("isTemporaryEmployee", Boolean.TRUE);
/* 390 */           accountType = ConstantsLiverpool.AccountType.DILISA;
/* 391 */           context.put("employeeAccountType", accountType);
/*     */           
/* 393 */           if (!isDisposicionEfectivo) {
/*     */             
/* 395 */             account = "36" + StringUtils.leftPad(account, 11, "0");
/* 396 */             account = Util.agregarDigito21(account);
/* 397 */             account = account + "01";
/*     */           } 
/* 399 */           accountLength = account.trim().length();
/* 400 */           if (ticket != null && ticket.getEmployee() != null) {
/* 401 */             ticket.getEmployee().setAccount(account);
/*     */           }
/* 403 */           context.put("account", account);
/*     */         } else {
/* 405 */           logger.debug("Lanzando digito verificador invalido validateDilisaRule");
/* 406 */           throw BcBusinessExceptionFactory.create(11093);
/*     */         } 
/*     */       } 
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 413 */     if (accountLength == 8 && !isDisposicionEfectivo) {
/*     */       
/* 415 */       boolean validaDigitoAlterno = storeOptions.isDigitAlternateAllowed();
/* 416 */       logger.debug("Util.validarCodigoLiverpool(account,validaDigitoAlterno): " + Util.validarCodigoLiverpool(account, validaDigitoAlterno) + " account: " + account + " validaDigitoAlterno: " + validaDigitoAlterno);
/*     */ 
/*     */       
/* 419 */       if (Util.validarCodigoLiverpool(account, validaDigitoAlterno)) {
/*     */ 
/*     */         
/* 422 */         inputDto.setLogo(Util.asignarLogoLiverpool(account, transactionType, isEmployee));
/*     */       } else {
/* 424 */         logger.debug("Lanzar digito verificador invalido ValidateDilisaRule2");
/* 425 */         throw BcBusinessExceptionFactory.create(11093);
/*     */       } 
/*     */       
/* 428 */       if (!isValidateAccountEmployee && !isConsulting && !inputDto.isDilisaVoucher() && 
/* 429 */         cvv2 != null) {
/* 430 */         validateSecurityCode(cvv2, context);
/*     */       }
/*     */     }
/* 433 */     else if (accountLength == 16 || accountLength == 8) {
/*     */ 
/*     */       
/* 436 */       if (Util.isMonederoRobustecido(storeOptions, inputDto)) {
/* 437 */         throw BcBusinessExceptionFactory.create(11099);
/*     */       }
/* 439 */       if (Util.validarCuentaBancaria(account) && !Util.isCardBinesList(storeOptions.getBinesDilisaNip(), account) && 
/* 440 */         !Util.isCardBinesList(storeOptions.getBinesLpcNip(), account) && !isAbonoPorDevolucion) {
/* 441 */         if (inputDto.isNewDilisa() && !isValidateAccountEmployee && !isConsulting && !inputDto.isDilisaVoucher() && (subtype == null || (
/* 442 */           !subtype.is(TransactionSubtype.PAYMENT_ON_ACCOUNT) && 
/* 443 */           !subtype.is(TransactionSubtypeLiverpool.PAYMENT_TOTAL_CARD)))) {
/*     */           
/* 445 */           if (!storeOptions.isTecleaTarjeta() && inputType.is(EntryMethodData.KYD) && !isKiosco) {
/* 446 */             throw BcBusinessExceptionFactory.create(11138);
/*     */           }
/*     */           
/* 449 */           validateSecurityCode(cvv2, context);
/*     */         } 
/*     */         
/* 452 */         if (cardType != null && cardType.equals("bancariaPropia")) {
/*     */           
/* 454 */           inputDto.setLogo(Util.asignarLogoVision(account, true));
/* 455 */           boolean isEmployeeLPC = context.getBool("isEmployeeLPC", false);
/* 456 */           if (isEmployee && !isEmployeeLPC && !isKiosco) {
/* 457 */             throw BcBusinessExceptionFactory.create(11096);
/*     */           }
/* 459 */         } else if (cardType != null && cardType.equals("dilisa") && inputType != null && inputType
/* 460 */           .is(EntryMethodData.SCNR) && context.getBool("isEWallet", false)) {
/*     */           
/* 462 */           inputDto.setLogo(Util.asignarLogoVision(account, false));
/* 463 */         } else if (cardType == null) {
/* 464 */           throw BcBusinessExceptionFactory.create(11099);
/*     */         } 
/* 466 */       } else if (Util.validarSalinas(account, transactionType) && Util.validarSalinasRocha(account)) {
/* 467 */         String value = account.substring(6, 9);
/* 468 */         if (value.equals("900")) {
/* 469 */           inputDto.setLogo("85");
/*     */         } else {
/* 471 */           inputDto.setLogo("81");
/*     */         } 
/* 473 */       } else if (!isBinDilisa && Util.validarCuentaFabricas(account)) {
/* 474 */         inputDto.setLogo(Util.asignarLogoLiverpool(account, transactionType, isEmployee));
/*     */         
/* 476 */         if (!isValidateAccountEmployee && !isConsulting && !inputDto.isDilisaVoucher() && 
/* 477 */           !isAbono.booleanValue() && !isVtaMonedero && !isAbonoPorDevolucion && !isPaymentAccount && !isDisposicionEfectivo && cardType != null && 
/* 478 */           !cardType.equals("monedero")) {
/* 479 */           validateSecurityCode(cvv2, context);
/*     */         }
/* 481 */       } else if (Util.validarDigito3(account)) {
/*     */         
/* 483 */         if (inputDto != null && inputDto.isNewDilisa() && transactionType != null && 
/* 484 */           !transactionType.is(TransactionSubtype.RETURN) && 
/* 485 */           !transactionType.is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION) && !isValidateAccountEmployee && !isConsulting && 
/* 486 */           !inputDto.isDilisaVoucher()) {
/*     */           
/* 488 */           if (!storeOptions.isTecleaTarjeta() && inputType.is(EntryMethodData.KYD) && !isKiosco) {
/* 489 */             throw BcBusinessExceptionFactory.create(11138);
/*     */           }
/*     */           
/* 492 */           if (context.getBool("validateLpcMonedero", false)) {
/* 493 */             if (storeOptions.isDilisaNip2() && inputType.is(EntryMethodData.MSR)) {
/* 494 */               throw BcBusinessExceptionFactory.create(11475);
/*     */             }
/*     */           }
/* 497 */           else if (storeOptions.isDilisaNip() && inputType.is(EntryMethodData.MSR)) {
/* 498 */             throw BcBusinessExceptionFactory.create(11475);
/*     */           } 
/*     */ 
/*     */           
/* 502 */           if ((!isAbono.booleanValue() && !cardType.equals("monedero")) || (isTraspaso && cardType
/* 503 */             .equals("monedero") && validRequiredSecurityCode(account))) {
/* 504 */             validateSecurityCode(cvv2, context);
/*     */           }
/*     */         } 
/*     */ 
/*     */         
/* 509 */         if (inputDto != null && !inputDto.isNewDilisa() && transactionType != null && 
/* 510 */           !storeOptions.isTecleaTarjeta() && inputType.is(EntryMethodData.KYD) && 
/* 511 */           !transactionType.is(TransactionSubtype.RETURN) && 
/* 512 */           !transactionType.is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION) && !isValidateAccountEmployee && !isConsulting && 
/* 513 */           !inputDto.isDilisaVoucher() && !isKiosco)
/*     */         {
/*     */           
/* 516 */           throw BcBusinessExceptionFactory.create(11138);
/*     */         }
/*     */ 
/*     */         
/* 520 */         if (accountLength == 8 && isDisposicionEfectivo) {
/* 521 */           inputDto.setLogo(Util.asignarLogoLiverpool(account, transactionType, isEmployee));
/*     */         } else {
/* 523 */           inputDto.setLogo(Util.asignarLogoVision(account, false));
/*     */         } 
/* 525 */         logger.debug("inputDto.getLogo(): " + inputDto.getLogo() + " isConsulting: " + isConsulting + " isEmployee: " + isEmployee);
/*     */ 
/*     */         
/* 528 */         if (inputDto.getLogo().equals("97") && !isConsulting && isEmployee) {
/*     */ 
/*     */           
/* 531 */           logger.debug("Lanzando digito verificador invalido ValidateDilisaRule3");
/* 532 */           throw BcBusinessExceptionFactory.create(11093);
/*     */         } 
/*     */       } 
/*     */       
/* 536 */       if (inputDto != null && StringUtils.isEmpty(inputDto.getLogo()) && inputType
/* 537 */         .is(EntryMethodData.SCNR) && context.getBool("isEWallet", false)) {
/* 538 */         boolean isLPC = cardType.equals("bancariaPropia");
/* 539 */         logger.debug("ValidateDilisaRule-isEwallet:" + isLPC);
/* 540 */         inputDto.setLogo(Util.asignarLogoVision(account, isLPC));
/*     */       } 
/*     */       
/* 543 */       if (cvv2 != null && !isValidateAccountEmployee && !isConsulting && !inputDto.isDilisaVoucher()) {
/* 544 */         validateSecurityCode(cvv2, context);
/*     */       }
/* 546 */     } else if (accountLength == 12 || accountLength == 11) {
/*     */ 
/*     */       
/* 549 */       String prefix = StringUtils.left(account, 2);
/* 550 */       if (!prefix.equals("26") && Util.validarDigito2(account))
/* 551 */       { inputDto.setLogo(Util.asignarLogoLiverpool(account, transactionType, isEmployee)); }
/* 552 */       else { if (prefix.equals("26") && Util.validarSalinasRocha(account)) {
/* 553 */           throw BcBusinessExceptionFactory.create(11095);
/*     */         }
/* 555 */         inputDto.setLogo("71"); }
/*     */ 
/*     */       
/* 558 */       if (cvv2 != null && !isValidateAccountEmployee && !isConsulting && !inputDto.isDilisaVoucher()) {
/* 559 */         validateSecurityCode(cvv2, context);
/*     */       }
/* 561 */     } else if (!isTemporaryEmployee) {
/* 562 */       throw BcBusinessExceptionFactory.create(11091);
/*     */     } 
/*     */     
/* 565 */     if (isEmployee || isPromassEmployee) {
/*     */       
/* 567 */       boolean LPCAccout = (cardType != null && cardType.equalsIgnoreCase("bancariaPropia"));
/*     */       
/* 569 */       if (ticket == null || ticket.getEmployee() == null || ticket.getEmployee().getAccountType() == null) {
/* 570 */         if (LPCAccout) {
/* 571 */           accountType = ConstantsLiverpool.AccountType.LPC;
/*     */         } else {
/* 573 */           accountType = ConstantsLiverpool.AccountType.DILISA;
/*     */         } 
/* 575 */         context.put("employeeAccountType", accountType);
/*     */       } 
/*     */ 
/*     */       
/* 579 */       logger.debug("logo a validar: " + inputDto.getLogo() + " - !isDesayunoEmpleado: " + (!isDesayunoEmpleado ? 1 : 0) + " - !esEmpleadoPlanta(): " + (
/* 580 */           !Util.esEmpleadoPlanta(inputDto.getLogo()) ? 1 : 0) + " - isTemporaryEmployee: " + isTemporaryEmployee);
/* 581 */       if (!isDesayunoEmpleado && !Util.esEmpleadoPlanta(inputDto.getLogo()) && !ignoreEmployeeValidation)
/*     */       {
/* 583 */         if (isTemporaryEmployee) {
/* 584 */           if (inputDto.getLogo().equals("101")) {
/* 585 */             inputDto.setLogo("100");
/*     */           }
/*     */         } else {
/* 588 */           throw BcBusinessExceptionFactory.create(11096);
/*     */         } 
/*     */       }
/* 591 */       inputDto.setIsEmployeeDilisa(Boolean.TRUE);
/*     */     
/*     */     }
/* 594 */     else if (!Util.esEmpleadoPlanta(inputDto.getLogo())) {
/*     */ 
/*     */ 
/*     */       
/* 598 */       boolean valid = (inputDto.getLogo() != null && (Util.esLogoCliente(inputDto.getLogo()) || inputDto.getLogo().equals("")));
/*     */       
/* 600 */       if (!valid) {
/* 601 */         logger.debug("inputDto.getLogo(): " + StringUtils.isEmpty(inputDto.getLogo()));
/* 602 */         if (StringUtils.isEmpty(inputDto.getLogo()) || inputDto.getLogo().equals("91")) {
/*     */           
/* 604 */           logger.debug("inputDto.getLog(): " + inputDto.getLogo());
/* 605 */           logger.debug("Lanzando digito verificador invalido ValidateDilisaRule4");
/*     */           
/* 607 */           throw BcBusinessExceptionFactory.create(11093);
/*     */         } 
/*     */ 
/*     */ 
/*     */         
/* 612 */         throw BcBusinessExceptionFactory.create(11097);
/*     */       } 
/*     */     } else {
/*     */       
/* 616 */       inputDto.setIsEmployeeDilisa(Boolean.TRUE);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private boolean validRequiredSecurityCode(String account) {
/* 623 */     boolean requiredSecurityCode = false;
/* 624 */     BigInteger accountInt = new BigInteger("0");
/*     */     try {
/* 626 */       accountInt = new BigInteger(account);
/* 627 */     } catch (Exception e) {
/* 628 */       logger.error("Error - validRequiredSecurityCode: " + e, e);
/*     */     } 
/* 630 */     if (accountInt.toString().length() == 16 && Integer.parseInt(accountInt.toString().substring(1, 2)) >= 3) {
/* 631 */       requiredSecurityCode = true;
/*     */     }
/* 633 */     return requiredSecurityCode;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private void validateSecurityCode(String cvv2, Context context) {
/* 639 */     if (context.getBool("trustedClient", false)) {
/*     */       return;
/*     */     }
/*     */     
/* 643 */     OperatorSession session = (OperatorSession)context.get("session");
/*     */     
/* 645 */     if (cvv2 == null) {
/*     */       
/*     */       try {
/* 648 */         (new ContextAssertions(context)).mandatory("cardPaymentinputCvv", String.class);
/* 649 */       } catch (BcBusinessException e) {
/* 650 */         FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("cardPaymentinputCvv", "alphanumeric", "", "labelInputCvvTitle");
/*     */ 
/*     */         
/* 653 */         if (session != null) {
/* 654 */           session.addFieldRequest((FieldRequest)fieldRequest);
/* 655 */           throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */         } 
/* 657 */         List fieldRequests = new ArrayList();
/* 658 */         fieldRequests.add(fieldRequest);
/* 659 */         throw new BcAdditionalDataRequiredException(fieldRequests);
/*     */       } 
/*     */     }
/*     */ 
/*     */     
/* 664 */     if (!StringUtils.isNumeric(cvv2)) {
/* 665 */       throw BcBusinessExceptionFactory.create(11094);
/*     */     }
/*     */     
/* 668 */     if (cvv2 != null && cvv2.length() != 3 && cvv2.length() != 0)
/* 669 */       throw BcBusinessExceptionFactory.create(11094); 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateDilisaRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */