/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import ar.com.retailsolutions.common.util.Base64;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.activities.impl.RepresentationsLiverpoolFactory;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.exception.BcBusinessExceptionLiverpoolFactory;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.exception.BcBusinessLiverpoolException;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.representations.ExceptionCardPaymentRepresentation;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.PinpadUtil;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.ICardPrefixDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.ICustomerStatusDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolCardPrefix;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.PuntosBancomerDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.TerminalCardConfigLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import com.synthesis.fwk.persistence.PersistenceException;
/*     */ import com.synthesis.fwk.util.encode.Base64;
/*     */ import java.io.IOException;
/*     */ import java.io.UnsupportedEncodingException;
/*     */ import java.util.ArrayList;
/*     */ import java.util.HashMap;
/*     */ import java.util.Map;
/*     */ import org.apache.commons.lang.StringUtils;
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
/*     */ public class ProcessCardResponseRule
/*     */   extends ProcessMessageAbstractRule
/*     */ {
/*     */   private static final int FIXED_MESSAGE_LENGTH = 245;
/*     */   private static final int DYNAMIC_MESSAGE_LENGTH = 768;
/*     */   private static final int MESSAGE_LENGTH_EMV = 251;
/*     */   private static final int MESSAGE_LENGTH_AMEX = 81;
/*     */   static Class array$B;
/*     */   
/*     */   private static void processResponsePuntosBancomer(Context ctx, byte[] response, String account, Boolean isbbvaPonit) {
/*     */     try {
/*  67 */       PuntosBancomerDTO puntosBancomerDTO = new PuntosBancomerDTO();
/*  68 */       if (ctx.get("puntosBancomerDto") != null) {
/*  69 */         puntosBancomerDTO = (PuntosBancomerDTO)ctx.get("puntosBancomerDto");
/*  70 */         puntosBancomerDTO.setSaldoConsultaPesos(puntosBancomerDTO.getSaldoPesos());
/*  71 */         if (puntosBancomerDTO.getSaldoDispExpPesos() != null) {
/*  72 */           puntosBancomerDTO.setSaldoConsultaPesos(puntosBancomerDTO
/*  73 */               .getSaldoPesos().add(puntosBancomerDTO.getSaldoDispExpPesos()));
/*     */         }
/*     */       } 
/*     */       
/*  77 */       String saldoRedimidoPesos = getStringPackedResponseValue(response, 69, 6);
/*  78 */       logger.debug("Saldo Redimidos en Pesos: " + saldoRedimidoPesos);
/*  79 */       puntosBancomerDTO
/*  80 */         .setSaldoRedimidoPesos((new DecimalNumber(saldoRedimidoPesos, 2)).div(DecimalNumber.HUNDRED));
/*     */ 
/*     */       
/*  83 */       String saldoRedimidoPuntos = getStringPackedResponseValue(response, 75, 5);
/*  84 */       logger.debug("Saldo Redimidos en Puntos: " + saldoRedimidoPuntos);
/*  85 */       puntosBancomerDTO.setSaldoRedimidoPuntos(Integer.valueOf(saldoRedimidoPuntos).toString());
/*     */ 
/*     */ 
/*     */ 
/*     */       
/*  90 */       String factorExp = getStringPackedResponseValue(response, 80, 1);
/*  91 */       logger.debug("Valor de exponenciación de Puntos: " + factorExp);
/*  92 */       puntosBancomerDTO.setFactorExp(factorExp);
/*     */ 
/*     */       
/*  95 */       String saldoPesos = getStringPackedResponseValue(response, 81, 6);
/*  96 */       logger.debug("Saldo Pesos: " + saldoPesos);
/*  97 */       puntosBancomerDTO.setSaldoPesos((new DecimalNumber(saldoPesos, 2)).div(DecimalNumber.HUNDRED));
/*     */ 
/*     */       
/* 100 */       String saldoAnteriorPuntos = getStringPackedResponseValue(response, 87, 5);
/* 101 */       logger.debug("Saldo Anterior Puntos: " + saldoAnteriorPuntos);
/* 102 */       puntosBancomerDTO.setSaldoAnteriorPuntos(Integer.valueOf(saldoAnteriorPuntos).toString());
/*     */ 
/*     */       
/* 105 */       String saldoAnteriorPesos = getStringPackedResponseValue(response, 92, 6);
/* 106 */       logger.debug("Saldo Anterior Pesos: " + saldoAnteriorPesos);
/* 107 */       puntosBancomerDTO.setSaldoAnteriorPesos((new DecimalNumber(saldoAnteriorPesos, 2)).div(DecimalNumber.HUNDRED));
/*     */ 
/*     */ 
/*     */       
/* 111 */       String vigenciaPromoExp = getStringPackedResponseValue(response, 98, 3);
/* 112 */       logger.debug("Vigencia Puntos Exponenciales: " + vigenciaPromoExp);
/* 113 */       puntosBancomerDTO.setVigenciaPromoExp(vigenciaPromoExp);
/*     */ 
/*     */ 
/*     */       
/* 117 */       String saldoRedimidoExpPesos = getStringPackedResponseValue(response, 101, 6);
/* 118 */       logger.debug("Saldo Puntos Exponenciales Redimidos en Pesos: " + saldoRedimidoExpPesos);
/* 119 */       puntosBancomerDTO
/* 120 */         .setSaldoRedimidoExpPesos((new DecimalNumber(saldoRedimidoExpPesos, 2)).div(DecimalNumber.HUNDRED));
/*     */ 
/*     */ 
/*     */       
/* 124 */       String saldoRedimidoExpPuntos = getStringPackedResponseValue(response, 107, 5);
/* 125 */       logger.debug("Saldo Puntos Exponenciales Redimidos en Puntos: " + saldoRedimidoExpPuntos);
/* 126 */       puntosBancomerDTO.setSaldoRedimidoExpPuntos(Integer.valueOf(saldoRedimidoExpPuntos).toString());
/*     */ 
/*     */ 
/*     */       
/* 130 */       String saldoDispExpPesos = getStringPackedResponseValue(response, 112, 6);
/* 131 */       logger.debug("Saldo Puntos Exponenciales Disponibles en Pesos: " + saldoDispExpPesos);
/* 132 */       puntosBancomerDTO.setSaldoDispExpPesos((new DecimalNumber(saldoDispExpPesos, 2)).div(DecimalNumber.HUNDRED));
/*     */ 
/*     */ 
/*     */       
/* 136 */       String saldoDispExpPuntos = getStringPackedResponseValue(response, 118, 5);
/* 137 */       logger.debug("Saldo Puntos Exponenciales Disponibles en Puntos: " + saldoDispExpPuntos);
/* 138 */       puntosBancomerDTO.setSaldoDispExpPuntos(Integer.valueOf(saldoDispExpPuntos).toString());
/*     */ 
/*     */       
/* 141 */       String saldoPuntos = getStringPackedResponseValue(response, 123, 5);
/* 142 */       logger.debug("Saldo Puntos: " + saldoPuntos);
/* 143 */       puntosBancomerDTO.setSaldoPuntos(Integer.valueOf(saldoPuntos).toString());
/*     */ 
/*     */       
/* 146 */       String poolId = getStringPackedResponseValue(response, 148, 4);
/* 147 */       logger.debug("Pool Id: " + poolId);
/* 148 */       puntosBancomerDTO.setPoolId(poolId);
/*     */       
/* 150 */       puntosBancomerDTO.setAccount(account);
/*     */ 
/*     */       
/* 153 */       if (isbbvaPonit != null && Boolean.FALSE.equals(isbbvaPonit)) {
/* 154 */         ctx.put("puntosBancomerAccepted", Boolean.FALSE);
/*     */       }
/*     */       
/* 157 */       puntosBancomerDTO.setPuntosBmerPayed(ctx.getBool("puntosBancomerAccepted", false));
/*     */       
/* 159 */       ctx.put("puntosBancomerDto", puntosBancomerDTO);
/*     */     }
/* 161 */     catch (Exception e) {
/* 162 */       logger.debug("Error parseando puntos bancomer: " + e, e);
/* 163 */       throw BcBusinessExceptionFactory.create(11401);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private static void processTagsResponse(Context context, byte[] pinpadTokens, InputMessageLiverpoolDTO inputDto, TicketLiverpool ticket) throws UnsupportedEncodingException {
/* 170 */     String token = new String(pinpadTokens, "ISO-8859-1");
/*     */     
/*     */     try {
/* 173 */       String tokenER = Util.getToken(token, "! ER");
/* 174 */       logger.debug("Obtenemos TokenER:" + tokenER);
/* 175 */       if (tokenER != null) {
/* 176 */         String data = StringUtils.right(tokenER, 2);
/* 177 */         if (data.startsWith("1")) {
/*     */ 
/*     */           
/* 180 */           context.put("forceKeys", Boolean.TRUE);
/* 181 */           ticket.setOptionalForceKeys(true);
/* 182 */           logger.debug("llaves en el próximo reinicio de la caja");
/* 183 */         } else if (data.startsWith("2")) {
/*     */ 
/*     */           
/* 186 */           inputDto.setForceKeysInjection(true);
/* 187 */           logger.debug("Se deberan inyectar llaves al finalizar la transaccion");
/*     */         } 
/* 189 */         if (data.substring(1).startsWith("1")) {
/*     */           
/* 191 */           inputDto.setActualizarBines(true);
/* 192 */           String bines = Util.getToken(token, "! ET");
/* 193 */           inputDto.setTokenET(bines);
/* 194 */           ticket.setActualizarBines(true);
/* 195 */           ticket.setTokenET(bines);
/* 196 */           logger.debug("Se deberan actualizar bines al finalizar la transaccion.");
/* 197 */           logger.debug("String de bines:" + bines);
/*     */         } 
/*     */       } 
/* 200 */     } catch (Exception e) {
/* 201 */       logger.error(e, e);
/*     */     } 
/*     */   }
/*     */   
/*     */   protected String doIt(Context ctx) {
/* 206 */     (new ContextAssertions(ctx)).optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B)
/* 207 */       .optional("transaction", TicketLiverpool.class);
/*     */     
/* 209 */     if (ctx.get("vtolStoreResponse") == null) {
/* 210 */       logger.debug("ProcessCardResponseRule-VTOL_STORE_RESPONSE null");
/* 211 */       return null;
/*     */     } 
/* 213 */     Boolean isbbvaPonit = (Boolean)ctx.get("useBBVAPoints");
/*     */     
/* 215 */     ICardPrefixDAO cardPrefixDao = (ICardPrefixDAO)DaoFactory.create(ICardPrefixDAO.class);
/* 216 */     EntryMethodData inputype = (EntryMethodData)ctx.get("entryMethod");
/* 217 */     String account = "";
/* 218 */     Integer bankCode = null;
/*     */     
/* 220 */     ICustomerStatusDAO customerStatusDao = (ICustomerStatusDAO)DaoFactory.create(ICustomerStatusDAO.class);
/*     */ 
/*     */     
/* 223 */     TicketLiverpool ticket = (TicketLiverpool)ctx.get("transaction");
/* 224 */     String cardType = (String)ctx.get("cardPaymentCardType");
/* 225 */     TerminalCardConfigLiverpool tcc = (TerminalCardConfigLiverpool)ctx.get("terminalTenderConfig");
/*     */ 
/*     */ 
/*     */     
/* 229 */     byte[] response = (byte[])ctx.get("vtolStoreResponse");
/*     */     
/* 231 */     if (response != null) {
/* 232 */       logger.debug("::DR:: response B64: " + Base64.encodeBytes(response));
/*     */     } else {
/* 234 */       logger.debug("::DR:: response B64: is NULL");
/*     */     } 
/*     */ 
/*     */     
/* 238 */     InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)ctx.get("cardPaymentResponseDto");
/* 239 */     LiverpoolCardPrefix prefix = (LiverpoolCardPrefix)ctx.get("cardPrefix");
/* 240 */     EntryMethodData inputType = (EntryMethodData)ctx.get("entryMethod");
/*     */     
/* 242 */     if (inputDto.getAccount() != null) {
/* 243 */       account = inputDto.getAccount();
/*     */     }
/*     */ 
/*     */     
/* 247 */     boolean esReverso = ctx.getBoolean("cardPaymentNormalReverse", Boolean.FALSE).booleanValue();
/* 248 */     Integer inputMode = inputDto.getInputMode();
/* 249 */     if (prefix != null) {
/* 250 */       if (prefix.getBankLiverpool() != null) {
/* 251 */         bankCode = new Integer(prefix.getBankLiverpool().getId());
/*     */       } else {
/* 253 */         logger.debug("SIN ID DE BANCO, VA A GENERAR EXCEPCION NO DEFINIDA, CORREGIR ID DE BANCO");
/*     */       } 
/*     */     }
/*     */     
/* 257 */     Integer planId = Integer.valueOf(inputDto.getPlan());
/* 258 */     boolean isPinPadReset = ctx.getBool("cardPaymentPinpadReset", false);
/* 259 */     DecimalNumber amount = (DecimalNumber)ctx.get("paymentAmount");
/* 260 */     Map responseMap = new HashMap();
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 265 */     int responseCode = getResponseCode(response);
/*     */ 
/*     */ 
/*     */     
/* 269 */     if (account != null && account.startsWith("0")) {
/* 270 */       account = account.substring(1);
/*     */     }
/*     */     
/* 273 */     String isoCodePuntosBancomer = "";
/* 274 */     String authorizationCode = "";
/* 275 */     String responseMessage = ProcessMessageAbstractRule.getResponseValue(response);
/*     */     
/* 277 */     responseMap.put("responseOriginal", responseMessage);
/*     */     
/* 279 */     String authorizationType = null;
/* 280 */     Boolean mustSendOfflineAuthorizationMessage = Boolean.FALSE;
/*     */ 
/*     */     
/* 283 */     if (responseCode != 1 && responseCode != 9 && 
/* 284 */       ticket != null) {
/* 285 */       ProcessMessageAbstractRule.messageErrorResponse(ticket, response, responseMessage, account, ctx);
/*     */     }
/*     */ 
/*     */     
/* 289 */     if (responseCode != 1 && ctx.getBool("isForceKeys", false)) {
/* 290 */       ArrayList resp = new ArrayList();
/* 291 */       resp.add(new Integer(responseCode));
/* 292 */       resp.add("ERROR AL INYECTAR LAS LLAVES");
/* 293 */       throw BcBusinessExceptionFactory.create(11013, resp.toArray());
/*     */     } 
/*     */ 
/*     */     
/* 297 */     boolean isCancel = (ticket != null && ticket.getType() != null && ticket.getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION));
/*     */ 
/*     */     
/* 300 */     if ((esReverso || isCancel) && (
/* 301 */       responseCode == 4 || responseCode == 9)) {
/* 302 */       processReverseMessageInfo(ctx, responseMessage, responseMap);
/* 303 */       return null;
/*     */     } 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 311 */     if (responseCode == 7) {
/* 312 */       responseMap.put("no.cics.error.response", responseMessage);
/*     */     }
/*     */     
/* 315 */     boolean searchPuntosBancomer = ctx.getBool("searchPuntosBancomer", false);
/*     */     
/* 317 */     if (responseCode != 1 && searchPuntosBancomer) {
/* 318 */       ArrayList resp = new ArrayList();
/* 319 */       resp.add(responseMessage);
/* 320 */       throw BcBusinessExceptionFactory.create(51203, resp
/* 321 */           .toArray());
/*     */     } 
/*     */     
/* 324 */     if (responseCode == 2) {
/* 325 */       ArrayList resp = new ArrayList();
/* 326 */       resp.add(new Integer(responseCode));
/* 327 */       resp.add(responseMessage);
/*     */       
/* 329 */       BcBusinessLiverpoolException bcBusinessException = (BcBusinessLiverpoolException)BcBusinessExceptionLiverpoolFactory.create(11013, resp.toArray());
/*     */       
/*     */       try {
/* 332 */         byte[] tagsRepsonse = getPinpadTag(response, bankCode);
/* 333 */         bcBusinessException.putAdditionalInformation("PINPAD_RESPONSE_EMV_TAGS", Base64.encodeBytes(tagsRepsonse));
/* 334 */         responseMap.put("PINPAD_RESPONSE_EMV_TAGS", Base64.encodeBytes(tagsRepsonse));
/* 335 */         ctx.put("cardPaymentResponseMap", responseMap);
/* 336 */         logger.debug("tagsRepsonse declinada Amex:" + PinpadUtil.getAscToHex(tagsRepsonse));
/* 337 */       } catch (Exception e) {
/* 338 */         logger.error("Error:" + e, e);
/*     */       } 
/*     */       
/* 341 */       ExceptionCardPaymentRepresentation rep = RepresentationsLiverpoolFactory.createForExceptionCardPayment(ctx);
/* 342 */       bcBusinessException.setRepresentation(rep);
/*     */       
/* 344 */       bcBusinessException.setContextString("02");
/* 345 */       throw bcBusinessException;
/* 346 */     }  if (responseCode == 1 || responseCode == 4 || responseCode == 7 || responseCode == 9)
/*     */     {
/*     */       
/* 349 */       if (responseCode == 1) {
/* 350 */         authorizationType = "ONLINE";
/*     */         
/*     */         try {
/* 353 */           authorizationCode = getAuthorizationCode(responseMessage.getBytes("ISO-8859-1"));
/* 354 */           logger.debug("authorizationCode: " + authorizationCode);
/* 355 */         } catch (UnsupportedEncodingException e) {
/* 356 */           logger.error("Error getAuthorizationCode:" + e, e);
/*     */         } 
/*     */ 
/*     */ 
/*     */         
/*     */         try {
/* 362 */           isoCodePuntosBancomer = getIsoCode(responseMessage.getBytes("ISO-8859-1"));
/* 363 */           logger.debug("isCode: " + isoCodePuntosBancomer);
/* 364 */         } catch (UnsupportedEncodingException e) {
/* 365 */           logger.error("Error getIsoCode:" + e, e);
/*     */         } 
/*     */ 
/*     */         
/* 369 */         boolean isPuntosBmerAccepted = ctx.getBool("puntosBancomerAccepted", false);
/*     */         
/* 371 */         boolean isPuntosBmerCard = ctx.getBool("isPuntosBancomerCard", false);
/*     */         
/* 373 */         boolean isConsultingPuntosBancomer = ctx.getBool("consultingPuntosBancomer", false);
/*     */         
/* 375 */         boolean isCancelTransaction = (ticket != null && ticket.getType() != null && ticket.getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION));
/*     */         
/* 377 */         if (!isCancelTransaction && isPuntosBmerCard && isbbvaPonit == null) {
/* 378 */           logger.debug("searchPuntosBancomer:" + searchPuntosBancomer + " isPuntosBmerCard:" + isPuntosBmerCard + " " + isPuntosBmerAccepted + " " + isConsultingPuntosBancomer + " saldo:" + 
/*     */               
/* 380 */               getStringPackedResponseValue(response, 81, 6));
/* 381 */           if (response.length > 87) {
/* 382 */             String saldoPesos = getStringPackedResponseValue(response, 81, 6);
/* 383 */             if (saldoPesos != null && !StringUtils.isNumeric(saldoPesos)) {
/* 384 */               logger.debug("Valor de respuesta en puntos en saldoPesos no es numerica:" + saldoPesos);
/* 385 */               saldoPesos = "000000";
/*     */             } 
/* 387 */             if (StringUtils.isNotBlank(saldoPesos) && StringUtils.isNumeric(saldoPesos)) {
/* 388 */               if (isConsultingPuntosBancomer || !searchPuntosBancomer || (searchPuntosBancomer && Float.parseFloat(saldoPesos) > 0.0D)) {
/* 389 */                 processResponsePuntosBancomer(ctx, response, account, isbbvaPonit);
/*     */               } else {
/* 391 */                 processResponsePuntosBancomer(ctx, response, account, isbbvaPonit);
/* 392 */                 logger.debug("Status code Aprobado con saldo cero en puntos");
/* 393 */                 throw BcBusinessExceptionFactory.create(11178);
/*     */               } 
/*     */             }
/*     */           } else {
/* 397 */             logger.debug("Longitud de respuesta de puntos incorrecta :" + response);
/* 398 */             ArrayList resp = new ArrayList();
/* 399 */             resp.add(new Integer(responseCode));
/* 400 */             resp.add("Error en consulta de puntos");
/* 401 */             throw BcBusinessExceptionFactory.create(11013, resp
/* 402 */                 .toArray());
/*     */           }
/*     */         
/* 405 */         } else if (!isCancelTransaction && isPuntosBmerCard && isbbvaPonit == null) {
/* 406 */           processResponsePuntosBancomer(ctx, response, account, isbbvaPonit);
/*     */         
/*     */         }
/*     */       
/*     */       }
/*     */       else {
/*     */         
/* 413 */         if ((inputMode != null && inputMode.equals(ConstantsLiverpool.PinpadConstant.FALLBACK_BAND)) || (prefix != null && prefix
/* 414 */           .isDebitCard())) {
/* 415 */           processReverseMessageInfo(ctx, responseMessage, responseMap);
/* 416 */           return null;
/*     */         } 
/*     */         
/* 419 */         if (responseCode == 4)
/*     */         {
/* 421 */           if (prefix != null && prefix.isDebitCard()) {
/* 422 */             if (responseCode != 9 && 
/* 423 */               account.startsWith("588772") && responseMessage.startsWith("73")) {
/* 424 */               int saldo = getPackedResponseValue(response, 10, 4);
/* 425 */               String logMessage = "Se encontró pago con: Tarjeta de Debito, cuenta \"Si Vale\" y el Mensaje de Respuesta comienza con \"73\"";
/* 426 */               throw BcBusinessExceptionFactory.create(51036, new String[] { logMessage, 
/* 427 */                     String.valueOf(saldo) });
/*     */             } 
/*     */             
/* 430 */             responseCode = 2;
/*     */           } 
/*     */         }
/*     */         
/* 434 */         if (responseCode == 9 || responseCode == 4 || responseCode == 7)
/*     */         {
/* 436 */           ctx.put("cardPaymentSendReverse", Boolean.TRUE);
/*     */         }
/*     */         
/* 439 */         if (responseCode != 1 && responseCode != 2) {
/*     */           
/* 441 */           if (responseMessage.startsWith("28")) {
/* 442 */             ctx.put("cardPaymentSendReverse", Boolean.TRUE);
/*     */           }
/*     */           
/* 445 */           if (responseCode == 4 && !responseMessage.startsWith("28") && planId != null && planId
/* 446 */             .intValue() == 0) {
/* 447 */             logger.debug("Inside:(responseCode == SOLICITAR_AUTORIZACION_4) && (!responseMessage.startsWith(28)) && (planId.intValue() == 0)");
/*     */ 
/*     */           
/*     */           }
/* 451 */           else if (cardType != null && cardType.equalsIgnoreCase("bancariaExterna")) {
/* 452 */             Integer returnValue = null;
/*     */ 
/*     */             
/*     */             try {
/* 456 */               byte tender = "0".getBytes()[0];
/* 457 */               if (tcc != null)
/* 458 */                 tender = tcc.getGsaId().byteValue(); 
/*     */               try {
/* 460 */                 returnValue = customerStatusDao.getCustomerAccountStatus(tender, account);
/* 461 */               } catch (RuntimeException runtimeException) {}
/*     */ 
/*     */             
/*     */             }
/* 465 */             catch (PersistenceException persistenceException) {}
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */             
/*     */             try {
/* 472 */               Integer floorLimit = prefix.getFloorLimit();
/* 473 */               floorLimit = new Integer(floorLimit.intValue() / 100);
/*     */               
/* 475 */               if (returnValue == null && floorLimit != null && amount
/* 476 */                 .doubleValue() <= floorLimit.doubleValue()) {
/*     */                 
/* 478 */                 responseCode = 1;
/*     */ 
/*     */ 
/*     */ 
/*     */                 
/* 483 */                 String transactionNumber = "000";
/* 484 */                 if (ticket != null) {
/* 485 */                   transactionNumber = ticket.getTransactionID().getTransactionNumber() + "";
/*     */                 }
/* 487 */                 responseMessage = "00 003" + pad0(transactionNumber, 4) + " APROBAC. POR LIMITE";
/*     */                 try {
/* 489 */                   authorizationCode = getAuthorizationCode(responseMessage
/* 490 */                       .getBytes("ISO-8859-1"));
/* 491 */                   logger.debug("authorizationCode Limite: " + authorizationCode);
/* 492 */                 } catch (IOException e) {
/* 493 */                   logger.error("Error getAuthorizationCode:" + e, e);
/*     */                 } 
/*     */                 
/* 496 */                 authorizationType = "APROBACION POR LIMITE";
/*     */                 
/* 498 */                 responseMap.remove("no.cics.error.response");
/*     */               } 
/* 500 */             } catch (RuntimeException runtimeException) {}
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 511 */     if (responseCode != 1) {
/* 512 */       responseMap.put("authorizationCode", authorizationCode);
/* 513 */       responseMap.put("responseMessage", responseMessage);
/* 514 */       responseMap.put("authorizationType", authorizationType);
/* 515 */       if (responseMessage != null && responseMessage.length() > 2) {
/* 516 */         responseMap.put("messageCode", responseMessage.substring(0, 2));
/*     */       }
/* 518 */       ctx.put("cardPaymentNeedTelephonic", Boolean.TRUE);
/* 519 */       ctx.put("cardPaymentResponseMap", responseMap);
/* 520 */       ctx.put("authorizationCode", authorizationCode);
/*     */     } 
/*     */ 
/*     */     
/* 524 */     logger.debug("authorizationCodeMap2: " + authorizationCode);
/* 525 */     responseMap.put("authorizationCode", authorizationCode);
/* 526 */     responseMap.put("authorizationCodeCard", authorizationCode);
/* 527 */     responseMap.put("responseMessage", responseMessage);
/* 528 */     responseMap.put("authorizationType", authorizationType);
/* 529 */     responseMap.put("mustSendOfflineAuthorizationMessage", mustSendOfflineAuthorizationMessage);
/* 530 */     responseMap.put("responseCode", new Integer(responseCode));
/*     */ 
/*     */     
/* 533 */     if (inputType.is(EntryMethodData.PPAD)) {
/*     */       
/* 535 */       if (bankCode == null) {
/* 536 */         bankCode = new Integer(0);
/*     */       }
/*     */ 
/*     */       
/* 540 */       if (responseCode == 1 && authorizationType != null && authorizationType.equals("ONLINE")) {
/*     */         
/* 542 */         if (bankCode.intValue() != 4) {
/* 543 */           byte[] pinpadTokens = getPinpadTokensString(response);
/* 544 */           if (pinpadTokens != null) {
/*     */             try {
/* 546 */               processTagsResponse(ctx, pinpadTokens, inputDto, ticket);
/*     */ 
/*     */ 
/*     */               
/* 550 */               responseMap.put("PINPAD_RESPONSE_TOKENS", 
/* 551 */                   Base64.encodeBytes(pinpadTokens));
/* 552 */               logger.debug("Los Tokens de VTOL:" + responseMap
/* 553 */                   .get("PINPAD_RESPONSE_TOKENS"));
/* 554 */             } catch (UnsupportedEncodingException e) {
/* 555 */               logger.error("Error:" + e, e);
/*     */             } 
/*     */           }
/*     */         } 
/*     */         
/* 560 */         if (!isPinPadReset && 
/* 561 */           inputMode != null && (inputMode.equals(ConstantsLiverpool.PinpadConstant.SMART_CHIP) || inputMode
/* 562 */           .equals(ConstantsLiverpool.PinpadConstant.CONTACTLESS))) {
/*     */           try {
/* 564 */             byte[] tagsRepsonse = getPinpadTag(response, bankCode);
/* 565 */             responseMap.put("PINPAD_RESPONSE_EMV_TAGS", 
/* 566 */                 Base64.encodeBytes(tagsRepsonse));
/* 567 */             logger.debug("tagsRepsonse:" + new String(tagsRepsonse, "ISO-8859-1"));
/* 568 */           } catch (Exception e) {
/* 569 */             logger.error("Error:" + e, e);
/*     */           } 
/*     */         }
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/* 576 */     if (authorizationCode != null) {
/* 577 */       logger.debug("authorizationCodeUltimo: " + authorizationCode);
/* 578 */       ctx.put("authorizationCode", authorizationCode);
/*     */     } 
/*     */     
/* 581 */     if (isoCodePuntosBancomer != null) {
/* 582 */       logger.debug("isoCodePuntosBancomer: " + isoCodePuntosBancomer);
/* 583 */       ctx.put("isoCodePuntosBancomer", isoCodePuntosBancomer);
/*     */     } 
/*     */ 
/*     */     
/* 587 */     ctx.put("cardPaymentResponseMap", responseMap);
/* 588 */     if (ticket != null) {
/* 589 */       ticket.set("cardPaymentResponseMap", responseMap);
/*     */     }
/*     */     
/* 592 */     if (isbbvaPonit != null && Util.isValidateCardBbva(ctx, cardPrefixDao, inputype)) {
/* 593 */       logger.debug("puntos bancomer true" + isbbvaPonit);
/* 594 */       processResBbvaPtos(ctx, response, account, isbbvaPonit);
/* 595 */       ticket.set("useBBVAPoints", ctx.get("useBBVAPoints"));
/*     */     } 
/*     */     
/* 598 */     return null;
/*     */   }
/*     */   
/*     */   private String pad0(String txt, int len) {
/* 602 */     if (txt.length() > len) return txt.substring(txt.length() - len); 
/* 603 */     String pad = "";
/* 604 */     for (; pad.length() + txt.length() < len; pad = pad + "0");
/* 605 */     return pad + txt;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private void processReverseMessageInfo(Context ctx, String responseMessage, Map responseMap) {
/* 611 */     ctx.put("cicsRejectPayment", Boolean.TRUE);
/* 612 */     responseMap.put("responseMessage", responseMessage);
/* 613 */     ctx.put("cardPaymentResponseMap", responseMap);
/* 614 */     ctx.put("cardPaymentSendReverse", Boolean.TRUE);
/*     */   }
/*     */ 
/*     */   
/*     */   public static byte[] getPinpadTag(byte[] response, Integer bankCode) throws UnsupportedEncodingException {
/* 619 */     logger.debug("AllResponseB64:" + Base64.encodeBytes(response) + " bankCode:" + bankCode);
/* 620 */     byte[] emvTag = new byte[255];
/* 621 */     int offset = 251;
/*     */     
/* 623 */     if (bankCode != null && bankCode.intValue() == 4) {
/* 624 */       offset = 81;
/*     */     }
/*     */     
/* 627 */     if (response.length - offset < 255) {
/* 628 */       System.arraycopy(response, offset, emvTag, 0, response.length - offset);
/*     */     } else {
/* 630 */       System.arraycopy(response, offset, emvTag, 0, 255);
/*     */     } 
/*     */     
/* 633 */     logger.debug("Hex AllResponse:" + PinpadUtil.getAscToHex(response));
/* 634 */     logger.debug("Hex emvTag:" + PinpadUtil.getAscToHex(emvTag));
/* 635 */     return emvTag;
/*     */   }
/*     */   
/*     */   private byte[] getPinpadTokensString(byte[] response) {
/* 639 */     if (response == null) {
/* 640 */       logger.debug("inside getPinpadTokensString Msj nulo");
/* 641 */       return null;
/*     */     } 
/* 643 */     int dynamicMessageRealLength = response.length - 245;
/* 644 */     logger.debug("inside getPinpadTokensString. Longitud: " + dynamicMessageRealLength);
/*     */     
/* 646 */     if (dynamicMessageRealLength <= 0) {
/* 647 */       return null;
/*     */     }
/*     */     
/* 650 */     byte[] pipadTokens = new byte[768];
/* 651 */     if (dynamicMessageRealLength < 768) {
/* 652 */       System.arraycopy(response, 245, pipadTokens, 0, dynamicMessageRealLength);
/*     */     } else {
/* 654 */       System.arraycopy(response, 245, pipadTokens, 0, 768);
/*     */     } 
/*     */     
/* 657 */     return pipadTokens;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public String getAuthorizationCode(byte[] responseMessage) {
/* 665 */     byte[] responseValue = new byte[8];
/* 666 */     System.arraycopy(responseMessage, 3, responseValue, 0, 8);
/* 667 */     String result = (new String(responseValue)).trim();
/* 668 */     if (result != null && result.length() > 0) {
/* 669 */       return Util.removeInvalidCharacter(result);
/*     */     }
/* 671 */     logger.debug("getAuthorizationCode obtenido igual a null, result:" + result);
/* 672 */     return "000000";
/*     */   }
/*     */ 
/*     */   
/*     */   public String getIsoCode(byte[] responseMessage) {
/* 677 */     byte[] responseValue = new byte[2];
/* 678 */     System.arraycopy(responseMessage, 0, responseValue, 0, 2);
/* 679 */     String result = (new String(responseValue)).trim();
/* 680 */     if (result != null && result.length() > 0) {
/* 681 */       return Util.removeInvalidCharacter(result);
/*     */     }
/* 683 */     logger.debug("get Isocode obtenido igual a null, result:" + result);
/* 684 */     return "00";
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private static void processResBbvaPtos(Context ctx, byte[] response, String account, Boolean isbbvaPonit) {
/* 690 */     logger.debug("esta entrando en parceo de puntos " + response);
/*     */     
/*     */     try {
/* 693 */       String saldoAnteriorPuntos = getStringPackedResponseValue(response, 83, 5);
/* 694 */       saldoAnteriorPuntos = saldoAnteriorPuntos.replaceFirst("^0*", "");
/* 695 */       logger.debug("Saldo Anterior Puntos: " + saldoAnteriorPuntos);
/*     */ 
/*     */       
/* 698 */       String saldoAnteriorPesos = getStringPackedResponseValue(response, 88, 6);
/* 699 */       saldoAnteriorPesos = saldoAnteriorPesos.replaceFirst("^0*", "");
/* 700 */       logger.debug("Saldo Anterior Pesos: " + saldoAnteriorPesos);
/*     */ 
/*     */       
/* 703 */       String saldoRedimidoPesos = getStringPackedResponseValue(response, 67, 4);
/* 704 */       saldoRedimidoPesos = saldoRedimidoPesos.replaceFirst("^0*", "");
/* 705 */       logger.debug("Redimidos en Pesos: " + saldoRedimidoPesos);
/*     */ 
/*     */       
/* 708 */       String saldoRedimidoPuntos = getStringPackedResponseValue(response, 71, 5);
/* 709 */       saldoRedimidoPuntos = saldoRedimidoPuntos.replaceFirst("^0*", "");
/* 710 */       logger.debug("Redimidos en Puntos: " + saldoRedimidoPuntos);
/*     */ 
/*     */ 
/*     */       
/* 714 */       String saldoPesos = getStringPackedResponseValue(response, 77, 6);
/* 715 */       saldoPesos = saldoPesos.replaceFirst("^0*", "");
/* 716 */       logger.debug("Saldo Actual en  Pesos: " + saldoPesos);
/*     */ 
/*     */       
/* 719 */       String saldoPuntos = getStringPackedResponseValue(response, 119, 5);
/* 720 */       saldoPuntos = saldoPuntos.replaceFirst("^0*", "");
/* 721 */       logger.debug("Saldo Puntos: " + saldoPuntos);
/*     */ 
/*     */       
/* 724 */       PuntosBancomerDTO puntosBancomerDTO = new PuntosBancomerDTO();
/* 725 */       puntosBancomerDTO.setSaldoPuntos(saldoPuntos.equals("") ? DecimalNumber.ZERO.toString() : saldoPuntos);
/* 726 */       DecimalNumber saldoPesosDcm = DecimalNumber.ZERO;
/* 727 */       if (StringUtils.isNotEmpty(saldoPesos) && StringUtils.isNumeric(saldoPesos)) {
/* 728 */         saldoPesosDcm = (new DecimalNumber(saldoPesos, 2)).div(DecimalNumber.HUNDRED);
/*     */       }
/* 730 */       puntosBancomerDTO.setSaldoPesos(saldoPesosDcm);
/* 731 */       puntosBancomerDTO.setSaldoRedimidoPuntos(saldoRedimidoPuntos.equals("") ? DecimalNumber.ZERO.toString() : saldoRedimidoPuntos);
/* 732 */       DecimalNumber saldoRedimidoDcm = DecimalNumber.ZERO;
/* 733 */       if (StringUtils.isNotEmpty(saldoRedimidoPesos) && StringUtils.isNumeric(saldoRedimidoPesos)) {
/* 734 */         saldoRedimidoDcm = (new DecimalNumber(saldoRedimidoPesos, 2)).div(DecimalNumber.HUNDRED);
/*     */       }
/* 736 */       DecimalNumber saldoRedimido = saldoRedimidoDcm;
/* 737 */       logger.debug("saldoRedimido: " + saldoRedimidoDcm);
/* 738 */       puntosBancomerDTO.setSaldoRedimidoPesos(saldoRedimido);
/* 739 */       puntosBancomerDTO.setSaldoAnteriorPuntos(saldoAnteriorPuntos);
/* 740 */       DecimalNumber saldoAnteriorPesosDcm = DecimalNumber.ZERO;
/* 741 */       if (StringUtils.isNotEmpty(saldoAnteriorPesos) && StringUtils.isNumeric(saldoAnteriorPesos)) {
/* 742 */         saldoAnteriorPesosDcm = (new DecimalNumber(saldoAnteriorPesos, 2)).div(DecimalNumber.HUNDRED);
/*     */       }
/* 744 */       puntosBancomerDTO.setSaldoAnteriorPesos(saldoAnteriorPesosDcm);
/*     */       
/* 746 */       puntosBancomerDTO.setFactorExp("00");
/* 747 */       logger.debug("puntos redimidos");
/*     */ 
/*     */ 
/*     */       
/* 751 */       ctx.put("puntosBancomerDto", puntosBancomerDTO);
/* 752 */       ctx.put("isPuntosBancomerCard", Boolean.TRUE);
/*     */ 
/*     */       
/* 755 */       if (Boolean.TRUE.equals(isbbvaPonit)) {
/* 756 */         ctx.put("resto", calculoPtos(ctx, saldoRedimido));
/*     */       }
/* 758 */       ctx.put("printerTemplate", "puntosBmer.vcl");
/*     */     }
/* 760 */     catch (Throwable e) {
/* 761 */       logger.error("Error parseando puntos bancomer: ", e);
/*     */     } 
/*     */   }
/*     */   
/*     */   public static String calculoPtos(Context ctx, DecimalNumber saldoRedimido) {
/* 766 */     DecimalNumber restoPuntos = null;
/*     */ 
/*     */     
/* 769 */     DecimalNumber paymentAmount = (DecimalNumber)ctx.get("paymentAmount", new DecimalNumber(DecimalNumber.ZERO));
/* 770 */     if (paymentAmount != null && saldoRedimido.less(paymentAmount)) {
/* 771 */       restoPuntos = paymentAmount.sub(saldoRedimido);
/* 772 */       logger.debug("revolventes" + restoPuntos);
/*     */     } 
/* 774 */     ctx.put("useBBVAPointsRevolvente", restoPuntos);
/* 775 */     return null;
/*     */   }
/*     */   
/*     */   public static void main(String[] args) {
/*     */     try {
/* 780 */       byte[] response = Base64.decode("AEQ5ARBDAAMQAQAAAAAAAAAAR3ITMBQVMyEBATgwMEAwMDg1MTg2NCAgICAgICAgICBBUFJPQkFE\nQSAgICAgICAgQAAAU0AAAAAFNAEAAAAZFmAAAAGXAAAAABlwAAAAAAAAAAAAAAAAAAAAAAAAAAAA\nAAAAAAAAAAGRZgAAAAAAAMAgICAgICAgICAgICAgMDAxMDBJTJKYMjEzMzAxNDE1MzMyMT0yNf//\ndh4AAAAAknJzBAiASTIAAAAAAAAAAJJyAAAAAAAAkrjmAP/5AAAAAAAAzAD/9ACAAH8KCjOoAAx0\nEJLsABa8DACASVsABwAMHGU=");
/*     */ 
/*     */ 
/*     */ 
/*     */       
/* 785 */       int responseCode = getResponseCode(response);
/* 786 */       System.out.println(responseCode);
/* 787 */       String responseMessage = ProcessMessageAbstractRule.getResponseValue(response);
/* 788 */       System.out.println(responseMessage);
/*     */       
/* 790 */       String saldoAnteriorPuntos = getStringPackedResponseValue(response, 69, 100);
/*     */       
/* 792 */       System.out.println("saldo puntos:" + saldoAnteriorPuntos);
/* 793 */       String campo1 = getStringPackedResponseValue(response, 67, 5);
/* 794 */       campo1 = campo1.replaceFirst("^0*", "");
/* 795 */       System.out.println("campo1 :" + campo1);
/* 796 */       String campo2 = getStringPackedResponseValue(response, 71, 5);
/* 797 */       campo2 = campo2.replaceFirst("^0*", "");
/* 798 */       System.out.println("campo2 :" + campo2);
/* 799 */       String campo3 = getStringPackedResponseValue(response, 77, 6);
/* 800 */       campo3 = campo3.replaceFirst("^0*", "");
/* 801 */       System.out.println("campo3 :" + campo3);
/* 802 */       String campo4 = getStringPackedResponseValue(response, 83, 5);
/* 803 */       campo4 = campo4.replaceFirst("^0*", "");
/* 804 */       System.out.println("campo4 :" + campo4);
/* 805 */       String campo5 = getStringPackedResponseValue(response, 88, 6);
/* 806 */       campo5 = campo5.replaceFirst("^0*", "");
/* 807 */       System.out.println("campo5 :" + campo5);
/* 808 */       String campo6 = getStringPackedResponseValue(response, 119, 5);
/* 809 */       campo6 = campo6.replaceFirst("^0*", "");
/* 810 */       System.out.println("campo6 :" + campo6);
/*     */ 
/*     */ 
/*     */     
/*     */     }
/* 815 */     catch (Throwable th) {
/* 816 */       System.out.println(th);
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessCardResponseRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */