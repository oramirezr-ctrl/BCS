/*      */ package com.synthesis.bridge.liverpool.bcore.business.rules.entry;
/*      */ 
/*      */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*      */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*      */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*      */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*      */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*      */ import com.synthesis.bridge.bcore.core.Context;
/*      */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*      */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*      */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*      */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*      */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*      */ import com.synthesis.bridge.bcore.i18n.Messages;
/*      */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.business.util.PinpadUtil;
/*      */ import com.synthesis.bridge.liverpool.bcore.business.util.printer.vcl.FormatUtilsLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*      */ import com.synthesis.fwk.util.encode.Base64;
/*      */ import java.io.UnsupportedEncodingException;
/*      */ import java.math.BigInteger;
/*      */ import java.util.ArrayList;
/*      */ import java.util.Hashtable;
/*      */ import java.util.List;
/*      */ import org.apache.commons.lang.StringUtils;
/*      */ import org.apache.log4j.Logger;
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ public class ReadPinpadMessageRule
/*      */   extends BusinessAbstractRule
/*      */ {
/*   41 */   private static final Logger logger = Logger.getLogger(ReadPinpadMessageRule.class.getName());
/*      */   
/*      */   public static final String ENCODING_8859 = "ISO-8859-1";
/*      */   
/*      */   public static final String MSG_C14 = "C14";
/*      */   
/*      */   public static final String MSG_C20 = "C20";
/*      */   
/*      */   public static final String MSG_C23 = "C23";
/*      */   
/*      */   public static final String MSG_C30 = "C30";
/*      */   
/*      */   public static final String MSG_C33 = "C33";
/*      */   
/*      */   public static final String MSG_C34 = "C34";
/*      */   
/*      */   public static final String MSG_C53 = "C53";
/*      */   public static final String MSG_C54 = "C54";
/*      */   public static final String MSG_I02 = "I02";
/*      */   public static final String MSG_Z4 = "Z4";
/*      */   public static final String MSG_Z7 = "Z7";
/*      */   public static final String MSG_Z8 = "Z8";
/*      */   public static final String MSG_Z9 = "Z9";
/*      */   public static final String MSG_Z10 = "Z10";
/*      */   public static final String MSG_Z11 = "Z11";
/*      */   public static final String MSG_Z12 = "Z12";
/*      */   public static final String MSG_CC1 = "CC1";
/*      */   public static final String MSG_C50 = "C50";
/*      */   public static final String MSG_ERROR = "MSG_ERROR";
/*      */   public static final String MSG_FALLBACK = "MSG_FALLBACK";
/*      */   public static final String MSG_ACK = "EMV_ACK";
/*      */   public static final String MSG_CTS = "EMV_CTS";
/*      */   public static final String TRX_KEY = "$#{TRX}";
/*      */   public static final int MAX_INTENTOS_FALLBACK = 2;
/*      */   
/*      */   protected String doIt(Context context) {
/*   77 */     (new ContextAssertions(context)).optional("entryMethod", EntryMethodData.class)
/*   78 */       .optional("isValidateAccountEmployee", Boolean.class)
/*   79 */       .optional("consulting", Boolean.class)
/*   80 */       .optional("transactionSubtype", TransactionSubtype.class)
/*   81 */       .optional("account", String.class);
/*      */     
/*   83 */     EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/*   84 */     OperatorSession session = (OperatorSession)context.get("session");
/*   85 */     TransactionSubtype subtype = (TransactionSubtype)context.get("transactionSubtype");
/*      */     
/*   87 */     if (inputType != null)
/*      */     {
/*      */       
/*   90 */       if (inputType.is(EntryMethodData.PPAD)) {
/*      */ 
/*      */ 
/*      */         
/*   94 */         if (context.getBool("isValidateAccountEmployee", false) || context
/*   95 */           .getBool("consulting", false) || context
/*   96 */           .getBool("validateLpcMonedero", false) || (subtype != null && (subtype
/*   97 */           .is(TransactionSubtypeLiverpool.PAYMENT_TOTAL_CARD) || subtype
/*   98 */           .is(TransactionSubtypeLiverpool.PAYMENT_SEGMENT_CARD) || subtype
/*   99 */           .is(TransactionSubtypeLiverpool.PROMASS_PAYMENT_SEGMENT_CARD) || subtype
/*  100 */           .is(TransactionSubtypeLiverpool.PROMASS_PAYMENT_TOTAL_CARD)))) {
/*  101 */           String account = context.getString("account");
/*  102 */           if (account != null && !account.trim().equals("")) {
/*  103 */             InputMessageLiverpoolDTO inputMessageLiverpoolDTO = new InputMessageLiverpoolDTO();
/*  104 */             inputMessageLiverpoolDTO.setAccount(account);
/*  105 */             context.put("cardPaymentResponseDto", inputMessageLiverpoolDTO);
/*  106 */             return null;
/*      */           } 
/*      */         } 
/*      */ 
/*      */         
/*      */         try {
/*  112 */           (new ContextAssertions(context)).mandatory("tokens", String.class);
/*  113 */         } catch (Exception e) {
/*  114 */           FieldRequest fieldRequest = new FieldRequest("tokens", "alphanumeric");
/*      */           
/*  116 */           if (session != null) {
/*  117 */             session.addFieldRequest(fieldRequest);
/*  118 */             throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*      */           } 
/*  120 */           List fieldRequests = new ArrayList();
/*  121 */           fieldRequests.add(fieldRequest);
/*  122 */           throw new BcAdditionalDataRequiredException(fieldRequests);
/*      */         } 
/*      */ 
/*      */ 
/*      */         
/*  127 */         String message = (String)context.get("tokens");
/*      */ 
/*      */ 
/*      */         
/*  131 */         logger.debug("InputMessageFromPPAD:: Base64: " + message);
/*      */ 
/*      */         
/*  134 */         byte[] resp = Base64.decode(message);
/*      */         
/*  136 */         InputMessageLiverpoolDTO pinpadDTO = new InputMessageLiverpoolDTO();
/*      */         try {
/*  138 */           String response = new String(resp, "ISO-8859-1");
/*  139 */           pinpadDTO.inicializa();
/*  140 */           processResponse(response, context, pinpadDTO);
/*      */           
/*  142 */           String cardType = (String)context.get("cardPaymentCardType");
/*  143 */           boolean setAccountOfTdo = true;
/*      */ 
/*      */           
/*  146 */           if (context.get("account") != null && cardType != null && (cardType
/*      */             
/*  148 */             .equals("bancariaPropia") || cardType
/*  149 */             .equals("dilisa"))) {
/*  150 */             setAccountOfTdo = false;
/*      */           }
/*  152 */           if (setAccountOfTdo) {
/*  153 */             context.put("account", pinpadDTO.getAccount());
/*      */           }
/*      */         }
/*  156 */         catch (UnsupportedEncodingException e1) {
/*  157 */           throw BcBusinessExceptionFactory.create(51072);
/*      */         } 
/*      */ 
/*      */         
/*  161 */         if (pinpadDTO.getResponseC54() == null) {
/*      */           
/*  163 */           context.put("cardPaymentResponseDto", pinpadDTO);
/*      */         } else {
/*      */           
/*  166 */           context.put("cardPaymentConfirmDto", pinpadDTO);
/*      */         } 
/*      */       } 
/*      */     }
/*      */     
/*  171 */     return null;
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   private void processResponse(String response, Context context, InputMessageLiverpoolDTO pinpadDTO) throws UnsupportedEncodingException {
/*  177 */     if (response.length() < 4) {
/*  178 */       logger.debug("Respuesta incorrecta del pinpad " + response);
/*  179 */       throw BcBusinessExceptionFactory.create(51072);
/*      */     } 
/*      */     
/*  182 */     pinpadDTO.setRequestMessage(response.substring(1, 4));
/*      */ 
/*      */     
/*  185 */     if (pinpadDTO.getRequestMessage().substring(0, 2).equals("Z4")) {
/*  186 */       pinpadDTO.setRequestMessage("Z4");
/*  187 */     } else if (pinpadDTO.getRequestMessage().substring(0, 2).equals("Z7")) {
/*  188 */       pinpadDTO.setRequestMessage("Z7");
/*      */     } 
/*      */     
/*  191 */     if (pinpadDTO.getRequestMessage().equals("C30")) {
/*  192 */       processResponseC30(response, pinpadDTO, context);
/*  193 */     } else if (pinpadDTO.getRequestMessage().equals("C33")) {
/*  194 */       processResponseC33(response, pinpadDTO);
/*  195 */     } else if (pinpadDTO.getRequestMessage().equals("C34")) {
/*  196 */       processResponseC34(response, pinpadDTO);
/*  197 */     } else if (pinpadDTO.getRequestMessage().equals("C20")) {
/*  198 */       processResponseC20(response, pinpadDTO);
/*  199 */     } else if (pinpadDTO.getRequestMessage().equals("C53")) {
/*  200 */       processResponseC53(response, pinpadDTO, context);
/*  201 */     } else if (pinpadDTO.getRequestMessage().equals("C54")) {
/*  202 */       processResponseC54(response, context, pinpadDTO);
/*  203 */     } else if (pinpadDTO.getRequestMessage().equals("Z4") || pinpadDTO
/*  204 */       .getRequestMessage().equals("C50")) {
/*  205 */       processResponseReadBin(response, pinpadDTO);
/*  206 */     } else if (pinpadDTO.getRequestMessage().equals("Z10")) {
/*  207 */       processResponseZ10(response, pinpadDTO);
/*  208 */     } else if (pinpadDTO.getRequestMessage().equals("Z11")) {
/*  209 */       processResponseZ11(response);
/*  210 */     } else if (pinpadDTO.getRequestMessage().equals("C14")) {
/*  211 */       processResponseC14(response);
/*  212 */     } else if (pinpadDTO.getRequestMessage().equals("Z8")) {
/*  213 */       processResponseZ8(response, pinpadDTO, context);
/*  214 */     } else if (pinpadDTO.getRequestMessage().equals("Z9")) {
/*  215 */       processResponseZ9(response, pinpadDTO);
/*  216 */     } else if (pinpadDTO.getRequestMessage().equals("Z7")) {
/*  217 */       processResponseZ7(pinpadDTO, context);
/*  218 */     } else if (pinpadDTO.getRequestMessage().equals("Z12")) {
/*  219 */       processResponseZ12(response, pinpadDTO, context);
/*  220 */     } else if (pinpadDTO.getRequestMessage().equals("CC1")) {
/*  221 */       processResponseCC1(response, pinpadDTO, context);
/*  222 */     } else if (!pinpadDTO.getRequestMessage().equals("I02") && 
/*  223 */       !pinpadDTO.getRequestMessage().equals("C23")) {
/*  224 */       logger.debug("PinPad Mensaje " + pinpadDTO.getRequestMessage() + " desconocido");
/*  225 */       throw BcBusinessExceptionFactory.create(51072);
/*      */     } 
/*      */     try {
/*  228 */       String accountNumber = getAccountNumber(pinpadDTO);
/*  229 */       if (accountNumber != null) {
/*  230 */         pinpadDTO.setAccount(accountNumber);
/*  231 */         pinpadDTO.setExpirationDate(getExpirationDate(pinpadDTO));
/*      */       }
/*      */     
/*  234 */     } catch (Exception e) {
/*  235 */       logger.error("Error set:" + e, e);
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private void processResponseC30(String response, InputMessageLiverpoolDTO pinpadDTO, Context context) throws UnsupportedEncodingException {
/*  248 */     String responseCode = response.substring(4, 6);
/*      */ 
/*      */     
/*  251 */     if (responseCode.equals("00")) {
/*  252 */       pinpadDTO.setInputMode(ConstantsLiverpool.PinpadConstant.SMART_CHIP);
/*      */       
/*  254 */       if (context.getInt("fallbackAttempts", 1) > 2) {
/*  255 */         throw BcBusinessExceptionFactory.create(51073).arg("E3");
/*      */       }
/*      */       
/*  258 */       byte[] tlv = { 79 };
/*      */       
/*  260 */       String tlvData = PinpadUtil.getAscToHex(PinpadUtil.getTLV(tlv, response).getBytes("ISO-8859-1"));
/*  261 */       if (!tlvData.substring(0, 10).equals("A000000003") && !tlvData.substring(0, 10).equals("A000000004"))
/*      */       {
/*  263 */         logger.debug("Error datos campo TLV 4F " + tlvData);
/*  264 */         throw BcBusinessExceptionFactory.create(51073)
/*  265 */           .arg("U1");
/*      */       }
/*      */     
/*  268 */     } else if (responseCode.equals("21")) {
/*      */       
/*  270 */       pinpadDTO.setInputMode(ConstantsLiverpool.PinpadConstant.PINPAD_BAND);
/*      */       
/*  272 */       if (context.getInt("fallbackAttempts", 1) == 2) {
/*  273 */         pinpadDTO.setInputMode(ConstantsLiverpool.PinpadConstant.FALLBACK_BAND);
/*      */       }
/*      */       
/*  276 */       bandaDivideTracks(response, pinpadDTO);
/*  277 */       if (pinpadDTO.getTrack2() == null) {
/*  278 */         logger.debug("Error obteniendo tracks por banda - response:" + response);
/*  279 */         throw BcBusinessExceptionFactory.create(51073)
/*  280 */           .arg("Track 2 inválido");
/*      */       } 
/*      */       
/*  283 */       if (pinpadDTO.getTrack1() != null)
/*  284 */         logger.debug("Mensaje C30 - track1:" + new String(pinpadDTO
/*  285 */               .getTrack1(), "ISO-8859-1")); 
/*  286 */       if (pinpadDTO.getTrack2() != null) {
/*  287 */         logger.debug("Mensaje C30 - track2:" + new String(pinpadDTO
/*  288 */               .getTrack2(), "ISO-8859-1"));
/*      */       }
/*      */     }
/*  291 */     else if (responseCode.equals("10") || responseCode.equals("22") || responseCode.equals("42")) {
/*      */       
/*  293 */       if (pinpadDTO.getIntentosFallback() <= 2) {
/*  294 */         pinpadDTO.setIntentosFallback(pinpadDTO.getIntentosFallback() + 1);
/*  295 */         pinpadDTO.setRequestMessage("MSG_FALLBACK");
/*  296 */         if (pinpadDTO.getIntentosFallback() <= 2) {
/*  297 */           pinpadDTO.setErrorMessage("FALLA EN CHIP REINTENTE");
/*      */         } else {
/*  299 */           pinpadDTO.setErrorMessage("USE LECTOR DE BANDA");
/*      */         } 
/*      */       } else {
/*  302 */         throw BcBusinessExceptionFactory.create(51073).arg("E3");
/*      */       } 
/*      */     } else {
/*  305 */       if (responseCode.equals("23")) {
/*  306 */         logger.debug("Mensaje C30 - Code:" + responseCode + " TARJETA REMOVIDA");
/*  307 */         throw BcBusinessExceptionFactory.create(51073)
/*  308 */           .arg("TARJETA REMOVIDA");
/*  309 */       }  if (responseCode.equals("99")) {
/*  310 */         logger.debug("Mensaje C30 - Code:" + responseCode + " RETIRAR TARJETA");
/*  311 */         throw BcBusinessExceptionFactory.create(51073)
/*  312 */           .arg("RETIRAR TARJETA");
/*      */       } 
/*  314 */       logger.debug("Mensaje C30 - Code:" + responseCode + " FALLA TARJETA CHIP");
/*  315 */       throw BcBusinessExceptionFactory.create(51073)
/*  316 */         .arg("FALLA TARJETA CHIP");
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private void processResponseC33(String response, InputMessageLiverpoolDTO pinpadDTO) throws UnsupportedEncodingException {
/*  330 */     String responseCode = response.substring(4, 6);
/*      */     
/*  332 */     if (responseCode.equals("00")) {
/*      */ 
/*      */       
/*  335 */       byte[] tlv = { -97, 39 };
/*  336 */       String tlvData = PinpadUtil.getAscToHex(PinpadUtil.getBytesIso8859(PinpadUtil.getTLV(tlv, response)));
/*      */ 
/*      */       
/*  339 */       if (tlvData.substring(0, 1).equals("8")) {
/*      */         
/*  341 */         pinpadDTO.setTrack1(null);
/*  342 */         pinpadDTO.setTrack2(obtieneTrack2Chip(response));
/*  343 */         pinpadDTO.setNombre(PinpadUtil.getTLV(new byte[] { 95, 32 }, response));
/*  344 */         pinpadDTO.setTokens(PinpadUtil.getTLV(new byte[] { -30 }, response).getBytes("ISO-8859-1"));
/*  345 */         pinpadDTO.setSecuence(PinpadUtil.getAscToHex(PinpadUtil.getBytesIso8859(PinpadUtil.getTLV(new byte[] { 95, 52 }, response))));
/*  346 */         pinpadDTO.setCriptograma(PinpadUtil.getAscToHex(PinpadUtil.getBytesIso8859(PinpadUtil.getTLV(new byte[] { -97, 38 }, response))));
/*  347 */         pinpadDTO.setNip(obtieneNip(response));
/*      */         
/*  349 */         logger.debug("Mensaje C33 procesado correctamente");
/*  350 */         if (pinpadDTO.getTrack1() != null)
/*  351 */           logger.debug("Mensaje C33 - track1:" + new String(pinpadDTO
/*  352 */                 .getTrack1(), "ISO-8859-1") + " nombre:" + pinpadDTO
/*  353 */               .getNombre()); 
/*  354 */         if (pinpadDTO.getTrack2() != null)
/*  355 */           logger.debug("Mensaje C33 - track2:" + new String(pinpadDTO
/*  356 */                 .getTrack2(), "ISO-8859-1")); 
/*  357 */         logger.debug("Mensaje C33 - tokens:" + new String(pinpadDTO
/*  358 */               .getTokens(), "ISO-8859-1") + " secuence:" + pinpadDTO
/*  359 */             .getSecuence() + " criptograma:" + pinpadDTO.getCriptograma() + " nip:" + pinpadDTO
/*  360 */             .isNip());
/*      */       } else {
/*  362 */         if (tlvData.substring(0, 2).equals("40")) {
/*      */           
/*  364 */           logger.debug("Error datos TLV 9F27 " + tlvData + " Aprobación offline no habilitada");
/*  365 */           throw BcBusinessExceptionFactory.create(51073)
/*  366 */             .arg("E5 Fallo Resultados EMV");
/*      */         } 
/*  368 */         if (tlvData.substring(0, 2).equals("00")) {
/*  369 */           String tlvData2 = PinpadUtil.getTLV(new byte[] { -107 }, response);
/*  370 */           if (tlvData2.substring(0, 2).equals("40")) {
/*  371 */             logger.debug("Error Datos Campo TLV 95 " + tlvData2 + " FALLA TARJETA CHIP");
/*  372 */             throw BcBusinessExceptionFactory.create(51073)
/*  373 */               .arg("FALLA TARJETA CHIP");
/*  374 */           }  if (tlvData2.substring(4, 6).equals("A0")) {
/*  375 */             logger.debug("Error Datos Campo TLV 95 " + tlvData2 + " TARJETA BLOQUEADA");
/*      */             
/*  377 */             throw BcBusinessExceptionFactory.create(51073)
/*  378 */               .arg("TARJETA BLOQUEADA");
/*      */           } 
/*  380 */           logger.debug("Error Datos Campo TLV 95 " + tlvData2 + " FALLA TARJETA CHIP");
/*      */           
/*  382 */           throw BcBusinessExceptionFactory.create(51073)
/*  383 */             .arg("FALLA TARJETA CHIP");
/*      */         } 
/*      */         
/*  386 */         logger.debug("Error Datos Campo TLV 9F27 " + tlvData + " debe retirar la tarjeta");
/*      */         
/*  388 */         throw BcBusinessExceptionFactory.create(51073)
/*  389 */           .arg("E5 Fallo Resultados EMV, RETIRE TARJETA");
/*      */       } 
/*  391 */     } else if (responseCode.equals("10") || responseCode.equals("21") || responseCode.equals("22") || responseCode
/*  392 */       .equals("42")) {
/*      */ 
/*      */ 
/*      */       
/*  396 */       if (pinpadDTO.getIntentosFallback() <= 2) {
/*  397 */         pinpadDTO.setIntentosFallback(pinpadDTO.getIntentosFallback() + 1);
/*  398 */         pinpadDTO.setRequestMessage("MSG_FALLBACK");
/*  399 */         if (pinpadDTO.getIntentosFallback() <= 2) {
/*  400 */           pinpadDTO.setErrorMessage("FALLA EN CHIP REINTENTE");
/*      */         } else {
/*  402 */           pinpadDTO.setErrorMessage("USE LECTOR DE BANDA");
/*      */         } 
/*      */       } else {
/*  405 */         throw BcBusinessExceptionFactory.create(51073)
/*  406 */           .arg("E5 Fallo Resultados EMV");
/*      */       } 
/*      */     } else {
/*      */       
/*  410 */       if (responseCode.equals("23")) {
/*  411 */         logger.debug("Error Status Mensaje " + responseCode + " TARJETA REMOVIDA");
/*  412 */         throw BcBusinessExceptionFactory.create(51073)
/*  413 */           .arg("TARJETA REMOVIDA");
/*  414 */       }  if (responseCode.equals("99")) {
/*  415 */         logger.debug("Error Status Mensaje " + responseCode + " RETIRAR TARJETA");
/*  416 */         throw BcBusinessExceptionFactory.create(51073)
/*  417 */           .arg("RETIRE TARJETA");
/*      */       } 
/*  419 */       logger.debug("Error Status Mensaje " + responseCode + " FALLA TARJETA CHIP");
/*  420 */       throw BcBusinessExceptionFactory.create(51073)
/*  421 */         .arg("FALLA TARJETA CHIP");
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private void processResponseC34(String response, InputMessageLiverpoolDTO pinpadDTO) throws UnsupportedEncodingException {
/*  435 */     String responseCode = response.substring(4, 6);
/*      */     
/*  437 */     if (responseCode.equals("00")) {
/*      */       
/*  439 */       String aux2 = PinpadUtil.getAscToHex(PinpadUtil.getTLV(new byte[] { -97, 39 }, response)
/*  440 */           .getBytes("ISO-8859-1"));
/*  441 */       String aux3 = PinpadUtil.getTLV(new byte[] { -118 }, response);
/*      */       
/*  443 */       if (pinpadDTO.getCode34().equals("00") || pinpadDTO.getCode34().equals("01")) {
/*  444 */         if (pinpadDTO.getCode34().equals("00") && aux2.substring(0, 1).equals("0")) {
/*      */           
/*  446 */           logger.debug("REVERSO 40, 9F27 " + aux2 + " autorizacion:" + pinpadDTO.getCode34());
/*      */           
/*  448 */           pinpadDTO.setEjPinpadErrorString("pinpad.error.mensaje.c34.uno" + aux2);
/*  449 */           pinpadDTO.setReverseForty(true);
/*  450 */           throw BcBusinessExceptionFactory.create(51073)
/*  451 */             .arg("REVERSO 40. RETIRE TARJETA");
/*  452 */         }  if (aux3.equals("00")) {
/*  453 */           logger.debug("getCode34 es correcto");
/*      */         } else {
/*      */           
/*  456 */           logger.debug("Mensaje C34 C8AH " + aux3 + " RETIRE TARJETA");
/*      */ 
/*      */           
/*  459 */           pinpadDTO.setEjPinpadErrorString("pinpad.error.mensaje.trx$#{TRX}pinpad.error.C34.11.8AH" + aux3);
/*      */           
/*  461 */           throw BcBusinessExceptionFactory.create(51073)
/*  462 */             .arg("C34-2 RETIRE TARJETA");
/*      */         } 
/*  464 */       } else if (!pinpadDTO.getCode34().equals(aux3)) {
/*      */         
/*  466 */         logger.debug("Mensaje C34 code " + pinpadDTO.getCode34() + " RETIRE TARJETA");
/*      */         
/*  468 */         pinpadDTO.setEjPinpadErrorString("pinpad.error.mensaje.trx$#{TRX}pinpad.error.C34.2" + aux3);
/*  469 */         throw BcBusinessExceptionFactory.create(51073)
/*  470 */           .arg("RETIRE TARJETA");
/*      */       } 
/*      */     } else {
/*  473 */       if (responseCode.equals("10") || responseCode.equals("21") || responseCode.equals("22") || responseCode
/*  474 */         .equals("42")) {
/*  475 */         logger.debug("Mensaje C34 Error Status Mensaje: " + responseCode);
/*      */         
/*  477 */         pinpadDTO
/*  478 */           .setEjPinpadErrorString("pinpad.error.mensaje.trx$#{TRX}pinpad.error.C34.5" + responseCode);
/*  479 */         throw BcBusinessExceptionFactory.create(51073)
/*  480 */           .arg("Error Status Mensaje C34");
/*  481 */       }  if (responseCode.equals("23")) {
/*  482 */         logger.debug("Mensaje C34 Error Status Mensaje: " + responseCode + " TARJETA REMOVIDA");
/*  483 */         logger.debug("TARJETA REMOVIDA POR VENDEDOR ANTES DE ENTREGAR RESPUESTA DE APROBACION DE EMISOR");
/*  484 */         throw BcBusinessExceptionFactory.create(51073)
/*  485 */           .arg("TARJETA REMOVIDA");
/*  486 */       }  if (responseCode.equals("99")) {
/*  487 */         logger.debug("Mensaje C34 Error Status Mensaje: " + responseCode + " RETIRAR TARJETA");
/*      */         
/*  489 */         pinpadDTO
/*  490 */           .setEjPinpadErrorString("pinpad.error.mensaje.trx$#{TRX}pinpad.error.C34.3" + responseCode);
/*  491 */         throw BcBusinessExceptionFactory.create(51073)
/*  492 */           .arg("E3 Validacion EMV fallo, RETIRE TARJETA");
/*      */       } 
/*  494 */       logger.debug("Mensaje C34 Error Status Mensaje: " + responseCode + " RETIRAR TARJETA");
/*  495 */       pinpadDTO
/*  496 */         .setEjPinpadErrorString("pinpad.error.mensaje.trx$#{TRX}pinpad.error.C34.4" + responseCode);
/*  497 */       throw BcBusinessExceptionFactory.create(51073)
/*  498 */         .arg("E3 Validacion EMV fallo, RETIRE TARJETA");
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private void processResponseC20(String response, InputMessageLiverpoolDTO pinpadDTO) {
/*  510 */     String responseCode = response.substring(4, 6);
/*      */     
/*  512 */     if (responseCode.equals("00")) {
/*  513 */       obtieneValoresC20(response, pinpadDTO);
/*      */     } else {
/*  515 */       logger.debug("Mensaje C20 Error Status Mensaje" + responseCode + " FALLA TARJETA CHIP");
/*  516 */       throw BcBusinessExceptionFactory.create(51073)
/*  517 */         .arg("FALLA TARJETA CHIP");
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   private void processResponseC53(String response, InputMessageLiverpoolDTO pinpadDTO, Context context) throws UnsupportedEncodingException {
/*  524 */     String responseCode = response.substring(4, 6);
/*      */     
/*  526 */     if (responseCode.equals("00") || responseCode.equals("22")) {
/*  527 */       pinpadDTO.setInputMode(ConstantsLiverpool.PinpadConstant.SMART_CHIP);
/*      */       
/*  529 */       if (responseCode.equals("22")) {
/*  530 */         pinpadDTO.setInputMode(ConstantsLiverpool.PinpadConstant.CONTACTLESS);
/*  531 */         pinpadDTO.setInputDevice(getInputDevice(context, response));
/*      */       } 
/*      */       
/*  534 */       if (context.getInt("fallbackAttempts", 1) > 2) {
/*  535 */         logger.debug("ContextKeysLiverpool.FALLBACK_ATTEMPTS:fallbackAttempts MAX_INTENTOS_FALLBACK:2 E3 Falla lectura de datos - 5");
/*  536 */         throw BcBusinessExceptionFactory.create(51073)
/*  537 */           .arg("E3 Falla lectura de datos");
/*      */       } 
/*      */       
/*  540 */       int tlv = PinpadUtil.getAscToInt(response.substring(6, 8).getBytes("ISO-8859-1"));
/*      */       
/*  542 */       if (response.length() >= tlv) {
/*  543 */         pinpadDTO.setTagsEMVPuntosMC(response.substring(1, tlv + 6).getBytes("ISO-8859-1"));
/*      */       }
/*  545 */       if (tlv == response.length() - 10) {
/*      */         
/*  547 */         pinpadDTO.setCommunication("ENCRYP");
/*  548 */         procesaTokens(response, pinpadDTO, context);
/*  549 */         pinpadDTO.setCriptograma(
/*  550 */             PinpadUtil.getAscToHex(PinpadUtil.getTLV(new byte[] { -97, 38
/*  551 */                 }, response).getBytes("ISO-8859-1")));
/*  552 */         logger.debug("Tarjeta por CHIP Criptograma:" + pinpadDTO.getCriptograma());
/*      */       } else {
/*      */         
/*  555 */         logger.debug("tlv.lenght:" + tlv + " response.length:" + (response.length() - 10) + " E3 Falla lectura de datos - 6");
/*  556 */         throw BcBusinessExceptionFactory.create(51073)
/*  557 */           .arg("E3 Falla lectura de datos");
/*      */       }
/*      */     
/*      */     } else {
/*      */       
/*  562 */       String tlvData = PinpadUtil.getTLVEncryption(new byte[] { -63 }, new byte[] { -31 }, response);
/*      */ 
/*      */ 
/*      */       
/*  566 */       if (StringUtils.right(tlvData, 2).equals("01")) {
/*      */         
/*  568 */         tlvData = PinpadUtil.getTLVEncryption(new byte[] { -63 }, new byte[] { -63 }, response);
/*      */         
/*  570 */         if (!tlvData.substring(0, 2).equals("00"))
/*      */         {
/*  572 */           pinpadDTO.setCommunication("ENCRYP");
/*  573 */           pinpadDTO.setInputMode(ConstantsLiverpool.PinpadConstant.PINPAD_MANUAL);
/*  574 */           procesaTokens(response, pinpadDTO, context);
/*  575 */           if (pinpadDTO.getTrack1() != null)
/*  576 */             logger.debug("Mensaje C53 - track1:" + new String(pinpadDTO
/*  577 */                   .getTrack1(), "ISO-8859-1") + " nombre:" + pinpadDTO
/*  578 */                 .getNombre()); 
/*  579 */           if (pinpadDTO.getTrack2() != null)
/*  580 */             logger.debug("Mensaje C53 - track2:" + new String(pinpadDTO
/*  581 */                   .getTrack2(), "ISO-8859-1")); 
/*  582 */           logger.debug("Mensaje C53 - Ingreso manual - tokens:" + new String(pinpadDTO
/*  583 */                 .getTokens(), "ISO-8859-1") + " secuence:" + pinpadDTO
/*  584 */               .getSecuence() + " criptograma:" + pinpadDTO.getCriptograma() + " nip:" + pinpadDTO
/*  585 */               .isNip());
/*      */         }
/*      */       
/*      */       }
/*  589 */       else if (responseCode.equals("21")) {
/*      */ 
/*      */         
/*  592 */         pinpadDTO.setInputMode(ConstantsLiverpool.PinpadConstant.PINPAD_BAND);
/*      */         
/*  594 */         String track2 = PinpadUtil.getTLVEncryption(new byte[] { -63 }, new byte[] { -63 }, response);
/*      */         
/*  596 */         if (track2.length() > 0) {
/*  597 */           pinpadDTO.setCommunication("ENCRYP");
/*  598 */           procesaTokens(response, pinpadDTO, context);
/*  599 */           logger.debug("Mensaje C53 ingreso por banda");
/*      */         } else {
/*      */           
/*  602 */           logger.debug("Mensaje C53 ingreso por banda pero no Cifrado, por bines de excepcion");
/*      */ 
/*      */           
/*  605 */           bandaDivideTracks(response, pinpadDTO);
/*  606 */           if (pinpadDTO.getTrack2() == null) {
/*  607 */             logger.debug("Error obteniendo tracks por banda - response:" + response);
/*      */ 
/*      */             
/*  610 */             throw BcBusinessExceptionFactory.create(51073)
/*  611 */               .arg("Error obteniendo track");
/*      */           } 
/*  613 */           if (pinpadDTO.getTrack1() != null)
/*  614 */             logger.debug("Mensaje C51 - track1:" + new String(pinpadDTO
/*  615 */                   .getTrack1(), "ISO-8859-1")); 
/*  616 */           if (track2 != null) {
/*  617 */             logger.debug("Mensaje C51 - track2:" + new String(pinpadDTO
/*  618 */                   .getTrack2(), "ISO-8859-1"));
/*      */           }
/*      */         } 
/*  621 */       } else if (responseCode.equals("10") || responseCode.equals("42")) {
/*      */ 
/*      */ 
/*      */         
/*  625 */         if (context.getInt("fallbackAttempts", 1) <= 2) {
/*      */           
/*  627 */           context.put("fallbackAttempts", new Integer(1 + context
/*  628 */                 .getInt("fallbackAttempts", 1)));
/*  629 */           pinpadDTO.setRequestMessage("MSG_FALLBACK");
/*      */           
/*  631 */           if (context.getInt("fallbackAttempts", 1) <= 2) {
/*  632 */             pinpadDTO.setErrorMessage("FALLA EN CHIP REINTENTE");
/*  633 */             context.put("isFallbackError", Boolean.TRUE);
/*      */           } else {
/*  635 */             pinpadDTO.setErrorMessage("USE LECTOR DE BANDA");
/*  636 */             context.put("isFallbackError", Boolean.TRUE);
/*      */           } 
/*      */         } else {
/*      */           
/*  640 */           throw BcBusinessExceptionFactory.create(51073)
/*  641 */             .arg("E5 Fallo Resultados EMV");
/*      */         } 
/*      */       } else {
/*  644 */         if (responseCode.equals("23")) {
/*  645 */           logger.debug("Error Status Mensaje " + responseCode + " TARJETA REMOVIDA");
/*  646 */           throw BcBusinessExceptionFactory.create(51073)
/*  647 */             .arg("TARJETA REMOVIDA");
/*  648 */         }  if (responseCode.equals("99")) {
/*  649 */           logger.debug("Error Status Mensaje " + responseCode + " RETIRAR TARJETA");
/*  650 */           throw BcBusinessExceptionFactory.create(51073)
/*  651 */             .arg("RETIRE TARJETA");
/*      */         } 
/*  653 */         logger.debug("Error Status Mensaje " + responseCode + " FALLA TARJETA CHIP");
/*  654 */         throw BcBusinessExceptionFactory.create(51073)
/*  655 */           .arg("FALLA TARJETA CHIP");
/*      */       } 
/*      */     } 
/*      */   }
/*      */   
/*      */   private void getInputMode(InputMessageLiverpoolDTO pinpadDTO, String input) {
/*  661 */     if (input.length() >= 3)
/*  662 */     { input = input.substring(1, 3);
/*  663 */       if (input.equals("01")) {
/*  664 */         pinpadDTO.setInputMode(ConstantsLiverpool.PinpadConstant.PINPAD_MANUAL);
/*  665 */       } else if (input.equals("90")) {
/*  666 */         pinpadDTO.setInputMode(ConstantsLiverpool.PinpadConstant.PINPAD_BAND);
/*  667 */       } else if (input.equals("80")) {
/*  668 */         pinpadDTO.setInputMode(ConstantsLiverpool.PinpadConstant.FALLBACK_BAND);
/*  669 */       } else if (input.equals("05")) {
/*  670 */         pinpadDTO.setInputMode(ConstantsLiverpool.PinpadConstant.SMART_CHIP);
/*  671 */       } else if (input.equals("07")) {
/*  672 */         pinpadDTO.setInputMode(ConstantsLiverpool.PinpadConstant.CONTACTLESS);
/*  673 */       } else if (input.equals("91")) {
/*  674 */         pinpadDTO.setInputMode(ConstantsLiverpool.PinpadConstant.MSR_CONTACTLESS);
/*      */       }  }
/*  676 */     else { pinpadDTO.setInputMode(ConstantsLiverpool.PinpadConstant.SMART_CHIP); }
/*      */   
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   private void procesaTokens(String response, InputMessageLiverpoolDTO pinpadDTO, Context context) throws UnsupportedEncodingException {
/*  683 */     logger.debug("DATOS OK DEL PINPAD");
/*      */     
/*  685 */     String input = getResponseFromTokenPosition(6, (byte)-63, (byte)-31, response);
/*  686 */     getInputMode(pinpadDTO, input);
/*  687 */     logger.debug("Input mode:" + input);
/*      */     
/*  689 */     pinpadDTO.setTrack1(null);
/*      */     
/*  691 */     String responseAux = "        ".concat(response.substring(8));
/*      */     
/*  693 */     obtieneTrack2ChipEncryption(response, pinpadDTO, context);
/*      */     
/*  695 */     String track2 = PinpadUtil.getTLVEncryption(new byte[] { -63 }, new byte[] { -63 }, responseAux);
/*      */     
/*  697 */     if (track2.length() > 1) {
/*  698 */       pinpadDTO.setTrack2(PinpadUtil.getAscToHex(track2.substring(1).getBytes("ISO-8859-1"))
/*  699 */           .getBytes("ISO-8859-1"));
/*      */     }
/*  701 */     int offset = responseAux.indexOf(new String(new byte[] { -63 }, "ISO-8859-1"));
/*  702 */     if (offset > 0) {
/*  703 */       String response2 = responseAux.substring(offset + 1);
/*  704 */       String name = PinpadUtil.getTLVEncryption(new byte[] { -63 }, new byte[] { -63 }, response2);
/*      */       
/*  706 */       if (name.length() > 1) {
/*  707 */         pinpadDTO.setNombre(armaNombre(name.substring(1)));
/*      */       }
/*      */     } 
/*  710 */     String cvv2 = obtainCardSecurityCode(responseAux);
/*  711 */     if (cvv2 != null && cvv2.length() >= 3) {
/*  712 */       pinpadDTO.setPlainCvv2(cvv2.getBytes("ISO-8859-1"));
/*  713 */       pinpadDTO.setCvv2(cvv2);
/*      */     } else {
/*  715 */       pinpadDTO.setPlainCvv2(null);
/*      */     } 
/*  717 */     String date = obtainCardExpirationDate(responseAux);
/*  718 */     if (date.length() > 0) {
/*  719 */       if (date.length() > 4) {
/*  720 */         date = date.substring(0, 4);
/*      */       }
/*  722 */       pinpadDTO.setPlainExpDate(date.getBytes("ISO-8859-1"));
/*      */     } else {
/*  724 */       pinpadDTO.setPlainExpDate(null);
/*      */     } 
/*      */     
/*  727 */     processTrack2BinExcepcion(response, pinpadDTO, context);
/*      */     
/*  729 */     pinpadDTO.setTokens(response.substring(1, response.length() - 2).getBytes("ISO-8859-1"));
/*      */     
/*  731 */     setTagsAttributes(pinpadDTO);
/*      */ 
/*      */     
/*      */     try {
/*  735 */       setTagsEMVLPC(pinpadDTO, response);
/*  736 */     } catch (Exception e) {
/*  737 */       logger.error("Error:" + e, e);
/*      */     } 
/*      */     
/*  740 */     logger.debug("C53 -> name:" + pinpadDTO.getNombre() + " acount:" + 
/*  741 */         FormatUtilsLiverpool.maskAccount(new String(pinpadDTO.getTrack2(), "ISO-8859-1")) + " tokens:" + new String(pinpadDTO
/*  742 */           .getTokens(), "ISO-8859-1"));
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private void setTagsEMVLPC(InputMessageLiverpoolDTO pinpadDTO, String response) throws UnsupportedEncodingException {
/*  752 */     pinpadDTO.setOrigResponse(response);
/*      */     
/*  754 */     PinpadUtil.setTagsEMVLPC(pinpadDTO, response);
/*      */   }
/*      */   
/*      */   private void setTagsAttributes(InputMessageLiverpoolDTO pinpadDTO) throws UnsupportedEncodingException {
/*  758 */     byte[] pinPadResponse = pinpadDTO.getTokens();
/*  759 */     Hashtable c53FieldsTable = new Hashtable();
/*  760 */     String pinPadResponseHexa = PinpadUtil.pinPadResponseToHexa(pinPadResponse);
/*      */     try {
/*  762 */       c53FieldsTable = PinpadUtil.parsePinPadResponseC53Fields(pinPadResponseHexa);
/*  763 */     } catch (Exception e) {
/*  764 */       logger.error("Error parseando respuesta del PinPad", e);
/*      */     } 
/*      */     
/*  767 */     String cardSequenceTLV = (String)c53FieldsTable.get("5F34");
/*  768 */     if (cardSequenceTLV != null && !cardSequenceTLV.equals("")) {
/*  769 */       String parameterTLV = cardSequenceTLV.substring(4);
/*  770 */       String lhexa = parameterTLV.substring(0, 2);
/*  771 */       int length = Integer.parseInt(lhexa, 16);
/*  772 */       if (length > 0) {
/*  773 */         pinpadDTO.setCardSequenceNumber(parameterTLV.substring(2, length * 2 + 2));
/*      */       }
/*      */     } 
/*      */     
/*  777 */     String e2Value = (String)c53FieldsTable.get("E2");
/*      */ 
/*      */     
/*  780 */     if (e2Value != null && !e2Value.equals("")) {
/*  781 */       pinpadDTO.setEmvFullGradeIcc(e2Value);
/*      */     } else {
/*  783 */       logger.debug("No se encontró campo E2 en respuesta del PinPad");
/*      */     } 
/*      */ 
/*      */     
/*  787 */     String tokenES = PinpadUtil.getToken(new String(pinPadResponse, "ISO-8859-1"), "! ES");
/*  788 */     String tokenEZ = PinpadUtil.getToken(new String(pinPadResponse, "ISO-8859-1"), "! EZ");
/*  789 */     String tokenEY = PinpadUtil.getToken(new String(pinPadResponse, "ISO-8859-1"), "! EY");
/*  790 */     if (tokenEY != null && tokenEY.length() <= 10)
/*  791 */       tokenEY = ""; 
/*  792 */     String tokens = tokenES + tokenEZ + tokenEY;
/*      */     
/*  794 */     if (tokens != null && !tokens.equals("")) {
/*      */       
/*  796 */       pinpadDTO.setChipTokens(tokens);
/*      */     } else {
/*  798 */       logger.debug("No se encontraron tokens en respuesta del PinPad");
/*      */     } 
/*      */   }
/*      */   
/*      */   private String obtainCardSecurityCode(String response) throws UnsupportedEncodingException {
/*  803 */     String securityCode = getResponseFromTokenPosition(5, (byte)-63, (byte)-63, response);
/*  804 */     if (securityCode != null && securityCode.length() >= 3) {
/*  805 */       int lengthTrack2 = securityCode.charAt(0);
/*  806 */       securityCode = StringUtils.right(securityCode, lengthTrack2);
/*      */     } 
/*  808 */     return securityCode;
/*      */   }
/*      */   
/*      */   private String obtainCardExpirationDate(String response) throws UnsupportedEncodingException {
/*  812 */     String expDate = getResponseFromTokenPosition(3, (byte)-63, (byte)-63, response);
/*  813 */     if (expDate.indexOf("=") >= 0) {
/*  814 */       String[] dateData = StringUtils.split(expDate, "=");
/*  815 */       return dateData[1];
/*      */     } 
/*  817 */     return "";
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private static String getResponseFromTokenPosition(int tokenCount, byte initToken, byte endingToken, String response) throws UnsupportedEncodingException {
/*  841 */     String initTokenString = new String(new byte[] { initToken }, "ISO-8859-1");
/*  842 */     String endingTokenString = new String(new byte[] { endingToken }, "ISO-8859-1");
/*  843 */     logger.debug("Se buscara el token numero " + tokenCount + " de tipo " + initToken);
/*  844 */     if (response.length() < 2) {
/*  845 */       logger.debug("La longitud de response es menor a dos. no se encuentra el valor");
/*  846 */       return "";
/*      */     } 
/*      */ 
/*      */ 
/*      */     
/*  851 */     if (StringUtils.countMatches(response, initTokenString) < tokenCount) {
/*  852 */       logger.debug("El numero de veces que aparece el token es menor al numero de token esperado para iniciar.");
/*  853 */       return "";
/*      */     } 
/*  855 */     String responseString = response;
/*  856 */     int offset = 0;
/*  857 */     for (int i = 0; i < tokenCount; i++) {
/*  858 */       offset = responseString.indexOf(initTokenString) + 1;
/*  859 */       if (offset > 0) {
/*  860 */         responseString = responseString.substring(offset);
/*      */       } else {
/*  862 */         logger.debug("No se encontró el byte " + endingTokenString + "numero " + tokenCount + "en la respuesta");
/*      */         
/*  864 */         return "";
/*      */       } 
/*      */     } 
/*      */ 
/*      */     
/*  869 */     responseString = initTokenString + responseString;
/*  870 */     logger.debug("responseString sobre el que se obtendra la respuesta: " + responseString);
/*  871 */     return PinpadUtil.getTLVEncryption(new byte[] { initToken }, new byte[] { endingToken }, responseString);
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private void processTrack2BinExcepcion(String response, InputMessageLiverpoolDTO pinpadDTO, Context context) throws UnsupportedEncodingException {
/*  887 */     int offset = response.indexOf(new String(new byte[] { -63 }, "ISO-8859-1"));
/*  888 */     if (offset > 0) {
/*      */       
/*  890 */       String response2 = response.substring(offset + 1);
/*  891 */       offset = response2.indexOf(new String(new byte[] { -63 }, "ISO-8859-1"));
/*  892 */       if (offset > 0) {
/*      */         
/*  894 */         String response3 = response2.substring(offset + 1);
/*      */         
/*  896 */         byte[] tlv = { -63 };
/*  897 */         String tlvData = PinpadUtil.getTLV(tlv, response3);
/*  898 */         pinpadDTO.setTrack2BinExcepcion(tlvData.getBytes("ISO-8859-1"));
/*  899 */         offset = response3.indexOf(new String(new byte[] { -63 }, "ISO-8859-1"));
/*  900 */         String response4 = response3.substring(offset + 1);
/*  901 */         tlv = new byte[] { -63 };
/*  902 */         tlvData = PinpadUtil.getTLV(tlv, response4);
/*  903 */         if (!tlvData.equals("")) {
/*  904 */           pinpadDTO.setTrack1(tlvData.getBytes());
/*      */         } else {
/*  906 */           pinpadDTO.setTrack1(null);
/*      */         } 
/*      */         
/*  909 */         pinpadDTO.setSecuence(
/*  910 */             PinpadUtil.getAscToHex(PinpadUtil.getTLV(new byte[] { 95, 52 }, response).getBytes()));
/*  911 */         pinpadDTO.setNip(obtieneNip(response));
/*      */       } 
/*      */     } 
/*      */   }
/*      */   
/*      */   private String armaNombre(String name) {
/*  917 */     int index = name.indexOf("/");
/*  918 */     if (index >= 0) {
/*  919 */       return name.substring(index + 1) + " " + name.substring(0, index);
/*      */     }
/*  921 */     return name;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private void processResponseC54(String response, Context context, InputMessageLiverpoolDTO pinpadDTO) throws UnsupportedEncodingException {
/*  928 */     boolean confirmPayment = context.getBool("cardPaymentConfirmMessage", false);
/*  929 */     if (!confirmPayment) {
/*  930 */       throw BcBusinessExceptionFactory.create(51072);
/*      */     }
/*      */     
/*  933 */     pinpadDTO.setResponseC54(response);
/*      */     
/*  935 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*      */ 
/*      */     
/*  938 */     InputMessageLiverpoolDTO oldDto = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*      */     
/*  940 */     if (response.length() <= 4) {
/*  941 */       pinpadDTO.setTimeOut(true);
/*      */       
/*      */       return;
/*      */     } 
/*  945 */     boolean isChipCardPayment = isChipCardPayment(oldDto);
/*  946 */     String responseCode = response.substring(4, 6);
/*  947 */     if (responseCode.equals("00")) {
/*      */       
/*  949 */       byte[] tlv = { -97, 39 };
/*      */       
/*      */       try {
/*  952 */         String tlvData = PinpadUtil.getAscToHex(PinpadUtil.getTLV(tlv, response).getBytes("ISO-8859-1"));
/*      */         
/*  954 */         if (!tlvData.startsWith("4") && !storeOptions.isLaboratoryStore() && isChipCardPayment) {
/*  955 */           pinpadDTO.setReverseForty(true);
/*  956 */           pinpadDTO.setErrorMessage(null);
/*      */           return;
/*      */         } 
/*  959 */       } catch (IndexOutOfBoundsException e) {
/*  960 */         logger.error("Error grave leyendo respuesta C54 pinpad:" + e, e);
/*  961 */         pinpadDTO.setReverseForty(true);
/*  962 */         pinpadDTO.setErrorMessage(null);
/*  963 */         if (context.get("tokens") != null) {
/*  964 */           String message = (String)context.get("tokens");
/*  965 */           logger.error("InputMessageFromPPAD:: Base64: " + message);
/*      */         } 
/*      */ 
/*      */         
/*      */         return;
/*      */       } 
/*  971 */     } else if (responseCode.equals("10") || responseCode.equals("21") || responseCode.equals("22") || responseCode
/*  972 */       .equals("42")) {
/*  973 */       String showMessage = "Mensaje C54 Error Status Mensaje: " + responseCode;
/*  974 */       pinpadDTO.setReverseForty(true);
/*  975 */       pinpadDTO.setErrorMessage(showMessage);
/*  976 */     } else if (responseCode.equals("23")) {
/*  977 */       logger.debug("TARJETA REMOVIDA POR VENDEDOR ANTES DE ENTREGAR RESPUESTA DE APROBACION DE EMISOR");
/*  978 */       String showMessage = Messages.get("pinpad.error.C54.2");
/*  979 */       pinpadDTO.setReverseForty(true);
/*  980 */       pinpadDTO.setErrorMessage(showMessage);
/*  981 */     } else if (responseCode.equals("62")) {
/*  982 */       String showMessage = Messages.get("pinpad.error.C54.3");
/*  983 */       logger.debug("Mensaje C54 " + showMessage);
/*  984 */       pinpadDTO.setReverseForty(true);
/*  985 */       pinpadDTO.setErrorMessage(showMessage);
/*  986 */     } else if (responseCode.equals("99")) {
/*  987 */       String showMessage = Messages.get("pinpad.error.C54.5");
/*  988 */       logger.debug("Mensaje C54 Error Status Mensaje: " + responseCode + " " + showMessage);
/*  989 */       pinpadDTO.setReverseForty(true);
/*  990 */       pinpadDTO.setErrorMessage(showMessage);
/*      */     } else {
/*  992 */       String showMessage = Messages.get("pinpad.error.C54.5");
/*  993 */       pinpadDTO.setReverseForty(true);
/*  994 */       pinpadDTO.setErrorMessage(showMessage);
/*      */     } 
/*      */   }
/*      */ 
/*      */   
/*      */   private boolean isChipCardPayment(InputMessageLiverpoolDTO oldDto) {
/* 1000 */     if (oldDto == null) {
/* 1001 */       return false;
/*      */     }
/* 1003 */     if (oldDto.getInputMode().intValue() == InputMessageLiverpoolDTO.SMART_CHIP.intValue()) {
/* 1004 */       return true;
/*      */     }
/* 1006 */     return false;
/*      */   }
/*      */ 
/*      */   
/*      */   private void processResponseReadBin(String response, InputMessageLiverpoolDTO pinpadDTO) throws UnsupportedEncodingException {
/* 1011 */     String responseCode = response.substring(3, 5);
/* 1012 */     if (responseCode.equals("00") || responseCode.equals("02")) {
/*      */       
/* 1014 */       byte[] tlv = { -63 };
/*      */       
/* 1016 */       String tlvData = PinpadUtil.getAscToHex(PinpadUtil.getTLV(tlv, response).getBytes("ISO-8859-1"));
/*      */       
/* 1018 */       String rightCar = tlvData.substring(tlvData.length() - 1, tlvData.length());
/* 1019 */       if (rightCar.equals("F")) {
/* 1020 */         tlvData = tlvData.substring(0, tlvData.length() - 1);
/*      */       }
/*      */       
/* 1023 */       pinpadDTO.setPan(tlvData);
/* 1024 */       pinpadDTO.setAccount(tlvData);
/*      */     }
/* 1026 */     else if (responseCode.equals("10") || responseCode.equals("22") || responseCode.equals("42")) {
/*      */ 
/*      */ 
/*      */       
/* 1030 */       if (pinpadDTO.getIntentosFallback() <= 2) {
/* 1031 */         pinpadDTO.setIntentosFallback(pinpadDTO.getIntentosFallback() + 1);
/* 1032 */         pinpadDTO.setRequestMessage("MSG_FALLBACK");
/* 1033 */         if (pinpadDTO.getIntentosFallback() <= 2) {
/* 1034 */           pinpadDTO.setErrorMessage("FALLA EN CHIP REINTENTE");
/*      */         } else {
/* 1036 */           pinpadDTO.setErrorMessage("USE LECTOR DE BANDA");
/*      */         } 
/*      */       } else {
/* 1039 */         throw BcBusinessExceptionFactory.create(51073)
/* 1040 */           .arg("E5 Fallo Resultados EMV");
/*      */       } 
/*      */     } else {
/*      */       
/* 1044 */       throw BcBusinessExceptionFactory.create(51073)
/* 1045 */         .arg("ERROR LECTURA TARJETA Z4");
/*      */     } 
/*      */   }
/*      */ 
/*      */   
/*      */   private void processResponseZ10(String response, InputMessageLiverpoolDTO pinpadDTO) throws UnsupportedEncodingException {
/* 1051 */     String responseCode = response.substring(4, 6);
/* 1052 */     if (responseCode.equals("00")) {
/* 1053 */       pinpadDTO.setAccount("0000");
/* 1054 */       pinpadDTO.setInputMode(ConstantsLiverpool.PinpadConstant.SMART_CHIP);
/* 1055 */       pinpadDTO
/* 1056 */         .setTokens(response.substring(1, response.length() - 2).getBytes("ISO-8859-1"));
/*      */     } else {
/* 1058 */       throw BcBusinessExceptionFactory.create(51073)
/* 1059 */         .arg("RESPUESTA DESCONOCIDA POR PARTE DEL PINPAD");
/*      */     } 
/*      */   }
/*      */   
/*      */   private void processResponseZ11(String response) {
/* 1064 */     String responseCode = response.substring(4, 6);
/* 1065 */     if (responseCode.equals("01"))
/*      */     {
/* 1067 */       throw BcBusinessExceptionFactory.create(51073)
/* 1068 */         .arg("ERROR EN PINPAD"); } 
/* 1069 */     if (responseCode.equals("02"))
/* 1070 */       throw BcBusinessExceptionFactory.create(51073)
/* 1071 */         .arg("LLAVE RSA INEXISTENTE"); 
/* 1072 */     if (responseCode.equals("03"))
/* 1073 */       throw BcBusinessExceptionFactory.create(51073)
/* 1074 */         .arg("CIFRADO RSA CORRUPTO"); 
/* 1075 */     if (responseCode.equals("04"))
/* 1076 */       throw BcBusinessExceptionFactory.create(51073)
/* 1077 */         .arg("PROBLEMAS CON  HSM"); 
/* 1078 */     if (!responseCode.equals("00")) {
/* 1079 */       throw BcBusinessExceptionFactory.create(51073)
/* 1080 */         .arg("ERROR SETEANDO LLAVES");
/*      */     }
/*      */   }
/*      */   
/*      */   private void processResponseC14(String response) {
/* 1085 */     String responseCode = response.substring(4, 6);
/* 1086 */     if (!responseCode.equals("00")) {
/* 1087 */       throw BcBusinessExceptionFactory.create(51073);
/*      */     }
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private void obtieneValoresC20(String response, InputMessageLiverpoolDTO pinpadDTO) {
/* 1097 */     int index = 6;
/* 1098 */     String aux = null;
/* 1099 */     for (int i = 0; i < 6; i++) {
/* 1100 */       int length = Integer.valueOf(response.substring(index, index + 3)).intValue() * 2;
/* 1101 */       aux = response.substring(index + 3, index + 3 + length);
/* 1102 */       index = index + 3 + length;
/* 1103 */       if (i == 0)
/* 1104 */         pinpadDTO.setArqc(aux); 
/* 1105 */       if (i == 4) {
/* 1106 */         pinpadDTO.setCvm(aux);
/*      */       }
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private boolean obtieneNip(String response) throws UnsupportedEncodingException {
/* 1118 */     String aux1 = PinpadUtil.getTLV(new byte[] { -97, 52 }, response);
/* 1119 */     char aux4 = ' ';
/*      */     
/* 1121 */     String strABuscar = new String(new byte[] { -62 }, "ISO-8859-1");
/* 1122 */     int offset = response.indexOf(strABuscar);
/* 1123 */     if (offset >= 0) {
/*      */ 
/*      */       
/* 1126 */       int offset2 = response.substring(offset + 1).indexOf(strABuscar);
/* 1127 */       if (offset2 >= 0) {
/*      */         
/* 1129 */         int offsetLenght = offset + 1 + offset2 + 2;
/* 1130 */         if (offsetLenght < response.length()) {
/* 1131 */           aux4 = response.charAt(offsetLenght);
/*      */         }
/*      */       } 
/*      */     } 
/*      */ 
/*      */     
/* 1137 */     if (aux1.length() > 2) {
/* 1138 */       char aux2 = aux1.charAt(2);
/* 1139 */       if (aux2 == '\002' && aux4 == '\000') {
/* 1140 */         return true;
/*      */       }
/*      */     } 
/* 1143 */     return false;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private byte[] obtieneTrack2Chip(String response) throws UnsupportedEncodingException {
/* 1154 */     byte[] tlv = { 87 };
/* 1155 */     String track2 = PinpadUtil.getTLV(tlv, response);
/*      */     
/* 1157 */     String strABuscar = new String(new byte[] { 95, 32 }, "ISO-8859-1");
/* 1158 */     int offset = response.indexOf(strABuscar);
/*      */     
/* 1160 */     if (offset >= 0) {
/* 1161 */       int length = (byte)response.charAt(offset + strABuscar.length());
/* 1162 */       String subStringAux = response.substring(offset + length, response.length());
/*      */       
/* 1164 */       strABuscar = new String(new byte[] { 87 }, "ISO-8859-1");
/* 1165 */       offset = subStringAux.indexOf(strABuscar);
/*      */       
/* 1167 */       if (offset > 0) {
/* 1168 */         length = (byte)subStringAux.charAt(offset + strABuscar.length());
/* 1169 */         track2 = subStringAux.substring(offset + strABuscar.length() + 1, offset + strABuscar
/* 1170 */             .length() + 1 + length);
/*      */       } 
/*      */     } 
/*      */     
/* 1174 */     track2 = PinpadUtil.getAscToHex(track2.getBytes("ISO-8859-1")).replace('D', '=');
/* 1175 */     int index = track2.indexOf('F');
/* 1176 */     if (index >= 0) {
/* 1177 */       track2 = track2.substring(0, index);
/*      */     }
/*      */     
/* 1180 */     return track2.getBytes("ISO-8859-1");
/*      */   }
/*      */ 
/*      */   
/*      */   private byte[] obtieneTrack2ChipEncryption(String response, InputMessageLiverpoolDTO pinpadDTO, Context context) throws UnsupportedEncodingException {
/* 1185 */     byte[] track2Chip = null;
/* 1186 */     byte[] tlvFrom = { -31 };
/* 1187 */     byte[] tlvTo = { -30 };
/* 1188 */     String track2 = PinpadUtil.getTLVEncryption(tlvFrom, tlvTo, response);
/*      */     
/* 1190 */     if (track2.length() > 0) {
/*      */       
/* 1192 */       track2Chip = track2.getBytes("ISO-8859-1");
/*      */       
/* 1194 */       tlvFrom = new byte[] { -97, 52, 3 };
/* 1195 */       tlvTo = new byte[] { -62 };
/* 1196 */       String autografa = "";
/* 1197 */       String tagC2 = "";
/* 1198 */       int offsetFrom = track2.indexOf(new String(tlvFrom, "ISO-8859-1"));
/* 1199 */       if (offsetFrom >= 0) {
/*      */         
/* 1201 */         int offsetTo = track2.substring(offsetFrom + 1).indexOf(new String(tlvTo, "ISO-8859-1"));
/* 1202 */         if (offsetTo > 0) {
/* 1203 */           tagC2 = StringUtils.left(track2.substring(offsetFrom + offsetTo + 3), 1);
/* 1204 */           autografa = track2.substring(offsetFrom + tlvFrom.length, offsetTo + offsetFrom + 1);
/*      */         } 
/*      */       } 
/*      */       
/* 1208 */       logger.debug("9F34: " + autografa);
/* 1209 */       logger.debug("C2: " + tagC2);
/*      */       
/* 1211 */       boolean isMobileTerminal = false;
/*      */       
/* 1213 */       ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*      */       
/* 1215 */       if (Util.isMobileTerminal(context, terminalDao)) {
/* 1216 */         isMobileTerminal = true;
/*      */       }
/*      */       
/* 1219 */       boolean isKioscoTerminal = false;
/* 1220 */       if (Util.isKioskoTerminal(context, terminalDao)) {
/* 1221 */         isKioscoTerminal = true;
/*      */       }
/*      */ 
/*      */ 
/*      */       
/* 1226 */       TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*      */ 
/*      */       
/* 1229 */       boolean isPaymentOnAccount = (ticket != null && ticket.getAdditionalSubType() != null && (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.PAYMENT_TOTAL_CARD) || ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.PAYMENT_SEGMENT_CARD)));
/*      */       
/* 1231 */       if (autografa.length() > 0 && tagC2.length() > 0) {
/*      */         
/* 1233 */         byte tag9F34 = StringUtils.right(autografa, 1).getBytes("ISO-8859-1")[0];
/*      */ 
/*      */         
/* 1236 */         byte signatureFlag = tagC2.getBytes("ISO-8859-1")[0];
/*      */ 
/*      */         
/* 1239 */         if (tag9F34 == 0 && signatureFlag == 1) {
/*      */           
/* 1241 */           pinpadDTO.setAutografa(true);
/* 1242 */         } else if (tag9F34 == 2 && signatureFlag == 0) {
/*      */           
/* 1244 */           pinpadDTO.setSinFirma(true);
/* 1245 */           pinpadDTO.setFirmaElectronica(true);
/* 1246 */         } else if (tag9F34 == 2 && signatureFlag == 1) {
/*      */           
/* 1248 */           pinpadDTO.setAutografa(true);
/* 1249 */         } else if (tag9F34 == 0 && signatureFlag == 0) {
/* 1250 */           logger.debug("00 = No se solicitó NIP a cliente, 00 No requiere firma en pagaré, NA: No se hace nada.");
/*      */         } 
/*      */       } 
/*      */ 
/*      */ 
/*      */ 
/*      */       
/* 1257 */       if (ticket != null && !ticket.getType().is(TransactionSubtypeLiverpool.SALE)) {
/* 1258 */         pinpadDTO.setQps(false);
/* 1259 */         pinpadDTO.setSinFirma(false);
/*      */       } 
/*      */       
/* 1262 */       if (pinpadDTO.isNewDilisa() && pinpadDTO.getCvv2() != null && !pinpadDTO.getCvv2().equals("")) {
/* 1263 */         pinpadDTO.setSinFirma(true);
/* 1264 */         pinpadDTO.setFirmaElectronica(true);
/*      */       } 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */       
/* 1314 */       tlvFrom = new byte[] { 79 };
/* 1315 */       tlvTo = new byte[] { -97, 18 };
/* 1316 */       String appID = PinpadUtil.getTLVEncryption(tlvFrom, tlvTo, track2);
/* 1317 */       if (appID.length() > 1) {
/* 1318 */         appID = PinpadUtil.getAscToHex(appID.substring(1).getBytes("ISO-8859-1"));
/* 1319 */         pinpadDTO.setAppID(appID);
/*      */         
/*      */         try {
/* 1322 */           offsetFrom = appID.indexOf("4F");
/* 1323 */           if (offsetFrom >= 0) {
/* 1324 */             logger.debug("Se encontro otro 0x4F:" + offsetFrom + " appID:" + appID);
/* 1325 */             while (offsetFrom >= 0) {
/* 1326 */               appID = appID.substring(offsetFrom + 4);
/* 1327 */               pinpadDTO.setAppID(appID);
/* 1328 */               logger.debug("appID ajustado:" + appID);
/* 1329 */               offsetFrom = appID.indexOf("4F");
/*      */             } 
/*      */           } 
/* 1332 */         } catch (Exception e) {
/* 1333 */           logger.error(e, e);
/*      */         } 
/*      */       } 
/*      */ 
/*      */ 
/*      */       
/*      */       try {
/* 1340 */         BigInteger desdeUno = BigInteger.valueOf(80L);
/*      */         
/* 1342 */         BigInteger hastaUno = BigInteger.valueOf(2L);
/* 1343 */         BigInteger hastaDos = BigInteger.valueOf(2L);
/*      */         
/* 1345 */         if (track2 != null && !track2.trim().equals("")) {
/* 1346 */           tlvFrom = new byte[] { desdeUno.byteValue() };
/* 1347 */           tlvTo = new byte[] { hastaUno.byteValue(), hastaDos.byteValue() };
/* 1348 */           String applicationLabel = PinpadUtil.getTLVEncryption(tlvFrom, tlvTo, track2);
/*      */           
/* 1350 */           if (applicationLabel != null && applicationLabel.length() > 3) {
/* 1351 */             applicationLabel = applicationLabel.trim();
/* 1352 */             applicationLabel = applicationLabel.substring(0, applicationLabel.length() - 2);
/* 1353 */             applicationLabel = applicationLabel.replaceAll("[^a-zA-Z0-9-\\s]+", "");
/* 1354 */             applicationLabel = applicationLabel.replaceAll("\\f", "").replaceAll("\\n", "").replaceAll("\\t", "").replaceAll("\\r", "");
/* 1355 */             pinpadDTO.setAppLabel(applicationLabel.trim());
/*      */           }
/*      */         
/*      */         } 
/* 1359 */       } catch (Exception e) {
/* 1360 */         logger.debug(e, e);
/*      */       } 
/*      */     } 
/*      */ 
/*      */     
/* 1365 */     logger.debug("obtieneTrack2ChipEncryption appID:" + pinpadDTO
/* 1366 */         .getAppID() + " autografa:" + pinpadDTO.isAutografa());
/* 1367 */     return track2Chip;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private void bandaDivideTracks(String response, InputMessageLiverpoolDTO pinpadDTO) throws UnsupportedEncodingException {
/* 1382 */     String strABuscar = new String(new byte[] { -62 }, "ISO-8859-1");
/* 1383 */     int offset = response.indexOf(strABuscar);
/*      */     
/* 1385 */     if (offset >= 0) {
/*      */       
/* 1387 */       int offsetT2 = offset + strABuscar.length();
/* 1388 */       int lengthT2 = (byte)response.charAt(offsetT2);
/* 1389 */       if (lengthT2 > 0) {
/*      */ 
/*      */         
/* 1392 */         byte[] track2 = response.substring(offsetT2 + 1, offsetT2 + 1 + lengthT2).getBytes("ISO-8859-1");
/*      */         
/* 1394 */         int offsetT1 = offset + strABuscar.length() + lengthT2 + 2;
/* 1395 */         int lengthT1 = (byte)response.charAt(offsetT1);
/*      */         
/* 1397 */         byte[] track1 = response.substring(offsetT1 + 1, offsetT1 + 1 + lengthT1).getBytes("ISO-8859-1");
/* 1398 */         pinpadDTO.setTrack1(track1);
/* 1399 */         pinpadDTO.setTrack2(getDataBetweenByte(track2, (byte)59, (byte)63));
/*      */       } 
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private byte[] getDataBetweenByte(byte[] data, byte initialSeparator, byte endSeparator) throws UnsupportedEncodingException {
/* 1416 */     int beginIndex = -1;
/* 1417 */     int endIndex = -1;
/* 1418 */     for (int i = 0; i < data.length; i++) {
/* 1419 */       if (beginIndex < 0) {
/* 1420 */         if (data[i] == initialSeparator) {
/* 1421 */           beginIndex = i;
/*      */         }
/* 1423 */       } else if (endIndex < 0 && 
/* 1424 */         data[i] == endSeparator) {
/* 1425 */         endIndex = i;
/* 1426 */         i = data.length;
/*      */       } 
/*      */     } 
/*      */     
/* 1430 */     if (beginIndex >= 0 && endIndex >= 0) {
/* 1431 */       return (new String(data, "ISO-8859-1")).substring(beginIndex + 1, endIndex)
/* 1432 */         .getBytes("ISO-8859-1");
/*      */     }
/* 1434 */     return null;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private String getAccountNumber(InputMessageLiverpoolDTO pinpadDTO) throws UnsupportedEncodingException {
/* 1445 */     if (pinpadDTO == null || pinpadDTO.getTrack2() == null) {
/* 1446 */       return null;
/*      */     }
/*      */     
/* 1449 */     String track2 = new String(pinpadDTO.getTrack2(), "ISO-8859-1");
/*      */ 
/*      */ 
/*      */ 
/*      */     
/* 1454 */     int ind = track2.indexOf("=");
/* 1455 */     if (ind > 0) {
/* 1456 */       return track2.substring(0, ind);
/*      */     }
/* 1458 */     String rightCar = track2.substring(track2.length() - 1, track2.length());
/* 1459 */     if (rightCar.equals("F")) {
/* 1460 */       track2 = track2.substring(0, track2.length() - 1);
/*      */     }
/* 1462 */     return track2;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private byte[] getExpirationDate(InputMessageLiverpoolDTO pinpadDTO) throws UnsupportedEncodingException {
/* 1473 */     String track2 = new String(pinpadDTO.getTrack2(), "ISO-8859-1");
/* 1474 */     int ind = track2.indexOf("=");
/* 1475 */     if (ind >= 0) {
/* 1476 */       ind++;
/* 1477 */       return track2.substring(ind, ind + 4).getBytes("ISO-8859-1");
/*      */     } 
/* 1479 */     track2 = new String(pinpadDTO.getTrack2BinExcepcion(), "ISO-8859-1");
/* 1480 */     ind = track2.indexOf("=");
/* 1481 */     if (ind >= 0) {
/* 1482 */       ind++;
/* 1483 */       return track2.substring(ind, ind + 4).getBytes("ISO-8859-1");
/*      */     } 
/*      */     
/* 1486 */     return "".getBytes("ISO-8859-1");
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   public static void main(String[] args) {}
/*      */ 
/*      */   
/*      */   private void processResponseZ8(String response, InputMessageLiverpoolDTO pinpadDTO, Context context) throws UnsupportedEncodingException {
/* 1495 */     String responseCode = response.substring(4, 6);
/* 1496 */     if (!responseCode.equals("00")) {
/* 1497 */       throw BcBusinessExceptionFactory.create(51073)
/* 1498 */         .arg("ERROR AL CARGAR LA MASTER KEY");
/*      */     }
/*      */ 
/*      */     
/* 1502 */     context.remove("requestKeyTransport");
/*      */   }
/*      */ 
/*      */   
/*      */   private void processResponseZ9(String response, InputMessageLiverpoolDTO pinpadDTO) throws UnsupportedEncodingException {
/* 1507 */     String responseCode = response.substring(4, 6);
/* 1508 */     if (!responseCode.equals("00")) {
/* 1509 */       throw BcBusinessExceptionFactory.create(51073)
/* 1510 */         .arg("ERROR AL CARGAR LA WORKING KEY");
/*      */     }
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private void processResponseZ7(InputMessageLiverpoolDTO pinpadDTO, Context context) throws UnsupportedEncodingException {
/* 1523 */     logger.debug("processResponseZ7...b64Original:" + context.get("tokens"));
/*      */     
/* 1525 */     String response = new String(Base64.decode((String)context.get("tokens")), "Cp858");
/*      */     
/* 1527 */     if (response != null && response.length() > 61) {
/* 1528 */       String storePinpad = response.substring(12, 16);
/* 1529 */       String nombrePinpad = response.substring(19, 23);
/* 1530 */       String versionPinpad = response.substring(24, 29);
/* 1531 */       String serialPinpad = response.substring(48, 61);
/*      */       
/* 1533 */       pinpadDTO.setStorePinpad(storePinpad);
/* 1534 */       pinpadDTO.setNombrePinpad(nombrePinpad);
/* 1535 */       pinpadDTO.setVersionPinpad(versionPinpad);
/* 1536 */       pinpadDTO.setSerialPinpad(serialPinpad);
/*      */     } 
/*      */     
/* 1539 */     logger.debug(PinpadUtil.getAscToHex(response.getBytes("Cp858")));
/*      */     
/* 1541 */     String longitud = PinpadUtil.getAscToHex(response.substring(5, 7).getBytes("Cp858"));
/* 1542 */     logger.debug("longitud: " + longitud);
/* 1543 */     if (!longitud.equals("0000")) {
/*      */       
/* 1545 */       pinpadDTO.setLongitudMsg(longitud);
/*      */ 
/*      */       
/* 1548 */       String initTokenString = new String(new byte[] { -63 }, "Cp858");
/* 1549 */       int index = response.indexOf(initTokenString);
/* 1550 */       logger.debug("index:" + index);
/*      */       
/* 1552 */       if (index != -1) {
/* 1553 */         pinpadDTO.setTokens(response.substring(7, index).getBytes("Cp858"));
/*      */       }
/*      */       
/* 1556 */       int offset = response.indexOf(initTokenString) + 1;
/* 1557 */       int lengVersion = PinpadUtil.getAscToInt(response.substring(offset, offset + 1).getBytes("Cp858"));
/* 1558 */       logger.debug("lenghtVersion: " + lengVersion);
/* 1559 */       int lengthToVersion = offset + 1 + lengVersion;
/* 1560 */       pinpadDTO.setVersionRSA(PinpadUtil.getAscToHex(response.substring(offset + 1, lengthToVersion).getBytes("Cp858")));
/* 1561 */       logger.debug("Version: " + pinpadDTO.getVersionRSA());
/* 1562 */       logger.debug(pinpadDTO.toString());
/* 1563 */       int lenghtLlave = PinpadUtil.getAscToInt(response.substring(lengthToVersion + 1, lengthToVersion + 1 + 2).getBytes("Cp858"));
/* 1564 */       logger.debug("lenghtLlave: " + lenghtLlave);
/*      */       
/* 1566 */       lengthToVersion = lengthToVersion + 1 + 2;
/* 1567 */       pinpadDTO.setLlaveAleatoriaRSA(PinpadUtil.getAscToHex(response.substring(lengthToVersion, lengthToVersion + lenghtLlave).getBytes("Cp858")));
/* 1568 */       logger.debug("Llave: " + pinpadDTO.getLlaveAleatoriaRSA());
/*      */ 
/*      */       
/* 1571 */       int lenghtCheckValue = PinpadUtil.getAscToInt(response.substring(lengthToVersion + lenghtLlave + 1, lengthToVersion + lenghtLlave + 1 + 1).getBytes("Cp858"));
/* 1572 */       logger.debug("LenghtCheckValue: " + lenghtCheckValue);
/* 1573 */       int lengthToCheckValue = lengthToVersion + lenghtLlave + 1 + 1 + lenghtCheckValue;
/* 1574 */       pinpadDTO.setCheckValueRSA(PinpadUtil.getAscToHex(response.substring(lengthToVersion + lenghtLlave + 1 + 1, lengthToCheckValue).getBytes("Cp858")));
/* 1575 */       logger.debug("CheckValue: " + pinpadDTO.getCheckValueRSA());
/*      */ 
/*      */       
/* 1578 */       int lengthCrc32 = PinpadUtil.getAscToInt(response.substring(lengthToCheckValue + 1, lengthToCheckValue + 1 + 1).getBytes("Cp858"));
/* 1579 */       logger.debug("lengthCrc32: " + lengthCrc32);
/* 1580 */       int lengthToCrc32 = lengthToCheckValue + 1 + 1 + lengthCrc32;
/* 1581 */       pinpadDTO.setCrc32RSA(PinpadUtil.getAscToHex(response.substring(lengthToCheckValue + 1 + 1, lengthToCrc32).getBytes("Cp858")));
/* 1582 */       logger.debug("Crc32: " + pinpadDTO.getCrc32RSA());
/*      */     } 
/*      */   }
/*      */ 
/*      */   
/*      */   private void processResponseZ12(String response, InputMessageLiverpoolDTO pinpadDTO, Context context) throws UnsupportedEncodingException {
/* 1588 */     String responseCode = response.substring(4, 6);
/* 1589 */     pinpadDTO.setStatusRSA(responseCode);
/*      */ 
/*      */     
/* 1592 */     context.remove("requestKeyTransport");
/*      */ 
/*      */     
/* 1595 */     context.put("requestRSA", Boolean.TRUE);
/*      */   }
/*      */   
/*      */   private void processResponseCC1(String response, InputMessageLiverpoolDTO pinpadDTO, Context context) throws UnsupportedEncodingException {
/* 1599 */     String responseCode = response.substring(4, 6);
/*      */   }
/*      */ 
/*      */   
/*      */   private String getInputDevice(Context context, String response) {
/* 1604 */     String inputDevice = null;
/*      */     try {
/* 1606 */       int index = response.indexOf("! CZ");
/* 1607 */       if (index >= 0) {
/* 1608 */         int init = index + 14;
/* 1609 */         int ending = init + 4;
/* 1610 */         if (response.length() > ending) {
/* 1611 */           String hexValue = response.substring(init, ending);
/* 1612 */           inputDevice = PinpadUtil.hexToChar(hexValue);
/* 1613 */           logger.debug("input device found: " + inputDevice);
/*      */         } 
/*      */       } 
/* 1616 */     } catch (Exception ex) {
/* 1617 */       logger.error("error obteniedo el inputDevice del ! CZ: " + ex);
/*      */     } 
/*      */     
/* 1620 */     return inputDevice;
/*      */   }
/*      */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\entry\ReadPinpadMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */