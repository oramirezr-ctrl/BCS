/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import ar.com.retailsolutions.common.util.Base64;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.items.ServicioCps;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.InfoGuga;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import java.text.ParseException;
/*     */ import java.text.SimpleDateFormat;
/*     */ import java.util.ArrayList;
/*     */ import java.util.HashMap;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ProcessBankCorrespondentResponseRule
/*     */   extends ProcessMessageAbstractRule
/*     */ {
/*     */   protected String doIt(Context context) {
/*  31 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */ 
/*     */     
/*  34 */     byte[] response = (byte[])context.get("vtolStoreResponse");
/*  35 */     logger.debug("::DR:: response B64: " + Base64.encodeBytes(response));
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
/* 113 */     int contador = 1;
/* 114 */     if (contador == 3);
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
/* 174 */     int responseCode = (new Integer(getResponseCode(response))).intValue();
/*     */ 
/*     */     
/* 177 */     String responseMessage = getResponseValue(response);
/*     */ 
/*     */     
/* 180 */     if (responseCode == 9 || responseCode == 7) {
/*     */ 
/*     */       
/* 183 */       responseMessage = Messages.get("error.CICS_DIDNT_RECEIVE_MESSAGE");
/* 184 */       throw BcBusinessExceptionFactory.create(51038, new String[] { responseMessage });
/*     */     } 
/* 186 */     if (responseCode == 4) {
/* 187 */       context.put("isGugaResponseAuthorizationOk", Boolean.FALSE);
/* 188 */       throw BcBusinessExceptionFactory.create(11526);
/*     */     } 
/*     */     
/* 191 */     if (responseCode == 1) {
/* 192 */       String messageType = (new String(getResponseSubArray(response, 2, 2))).trim();
/* 193 */       responseMessage = Messages.get("error.CICS_DIDNT_RECEIVE_MESSAGE");
/* 194 */       if (messageType != null && StringUtils.isNumeric(messageType)) {
/* 195 */         Integer messageTypeInteger = new Integer(messageType);
/* 196 */         if (messageTypeInteger.intValue() == 7) {
/* 197 */           throw BcBusinessExceptionFactory.create(11012, new String[] { responseMessage });
/*     */         }
/*     */       } 
/*     */     } 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 206 */     if (responseCode == 2) {
/* 207 */       String info_Gral_Usuario = new String(getResponseSubArray(response, 67, 650));
/* 208 */       String info_gral_texto = new String(getResponseSubArray(response, 29, 38));
/* 209 */       responseMessage = Messages.get("error.CICS_DIDNT_RECEIVE_MESSAGE");
/* 210 */       Integer gugaCodeResponse = new Integer(0);
/* 211 */       String codigoRespuesta = "";
/* 212 */       if (info_Gral_Usuario != null) {
/* 213 */         String[] fields = info_Gral_Usuario.split("!");
/* 214 */         if (fields != null && fields.length > 3) {
/* 215 */           String tamano = fields[3];
/* 216 */           if (StringUtils.isNumeric(tamano) && (new Integer(tamano)).intValue() > 0) {
/* 217 */             responseMessage = fields[4].substring(0, (new Integer(tamano)).intValue() - 1);
/*     */           }
/*     */         } 
/*     */       } 
/* 221 */       if (info_gral_texto != null && info_gral_texto.length() >= 3) {
/* 222 */         codigoRespuesta = info_gral_texto.substring(0, 3);
/* 223 */         logger.debug("CodigoRespuesta:" + codigoRespuesta);
/* 224 */         if (StringUtils.isNumeric(codigoRespuesta)) {
/* 225 */           gugaCodeResponse = new Integer(codigoRespuesta);
/*     */         }
/*     */       } 
/* 228 */       if (gugaCodeResponse.intValue() == 8 || gugaCodeResponse.intValue() == 71 || gugaCodeResponse.intValue() == 72) {
/* 229 */         context.put("isGugaResponseAuthorizationOk", Boolean.FALSE);
/* 230 */         throw BcBusinessExceptionFactory.create(11526);
/*     */       } 
/*     */     } 
/*     */     
/* 234 */     String Info_Gral_Usuario = new String(getResponseSubArray(response, 67, 650));
/* 235 */     logger.debug("responseCode:" + responseCode + "   Info_Gral_Usuario:" + Info_Gral_Usuario);
/*     */     
/* 237 */     if (responseCode == 2) {
/* 238 */       String[] fields = Info_Gral_Usuario.split("!");
/* 239 */       if (fields.length > 2) {
/*     */         
/* 241 */         String tamano = fields[3];
/* 242 */         if (StringUtils.isNumeric(tamano) && tamano.length() > 0) {
/* 243 */           responseMessage = fields[4].substring(0, Integer.parseInt(fields[3])).trim();
/*     */         }
/*     */       } 
/* 246 */       throw BcBusinessExceptionFactory.create(51038, new String[] { responseMessage });
/*     */     } 
/*     */     
/* 249 */     if (context.get("isGugaResponseAuthorizationOk") != null) {
/* 250 */       context.remove("isGugaResponseAuthorizationOk");
/*     */     }
/*     */ 
/*     */ 
/*     */     
/* 255 */     if (Info_Gral_Usuario != null) {
/*     */       
/* 257 */       String[] fields = Info_Gral_Usuario.split(";");
/* 258 */       List montos = new ArrayList();
/*     */       
/* 260 */       Map camposVtolStore = new HashMap();
/* 261 */       List camposMostrar = new ArrayList();
/* 262 */       List camposImprimir = new ArrayList();
/* 263 */       List camposImprimirConE = new ArrayList();
/* 264 */       List camposImprimirSinE = new ArrayList();
/* 265 */       List camposCombo = new ArrayList();
/* 266 */       Map camposSolicitar = new HashMap();
/* 267 */       if (fields.length > 0)
/*     */       {
/* 269 */         for (int i = 0; i < fields.length; i++) {
/*     */           
/* 271 */           String campos = fields[i].trim();
/* 272 */           logger.debug("Campos:" + campos);
/* 273 */           String[] dataByField = campos.split("!");
/* 274 */           String nombre = dataByField[0];
/* 275 */           if (dataByField.length > 1) {
/* 276 */             int op = (new Integer(dataByField[2])).intValue();
/* 277 */             switch (op) {
/*     */               
/*     */               case 0:
/* 280 */                 camposMostrar.add(campos);
/*     */                 break;
/*     */               
/*     */               case 1:
/* 284 */                 camposMostrar.add(campos);
/* 285 */                 camposVtolStore.put(nombre, campos);
/*     */                 
/* 287 */                 if (nombre.equals("MONTO")) {
/* 288 */                   List amountList = new ArrayList();
/* 289 */                   String monto = dataByField[4].substring(0, Integer.parseInt(dataByField[3])).trim();
/* 290 */                   DecimalNumber amountContext = (new DecimalNumber(monto)).newScale(2);
/* 291 */                   amountList.add(amountContext);
/* 292 */                   context.remove("amountsListServicesPaymentAndExternalCards");
/* 293 */                   context.put("amountsListServicesPaymentAndExternalCards", amountList);
/*     */                 } 
/*     */                 break;
/*     */ 
/*     */               
/*     */               case 2:
/* 299 */                 camposVtolStore.put(nombre, campos);
/*     */                 break;
/*     */ 
/*     */               
/*     */               case 3:
/* 304 */                 camposVtolStore.put(nombre, campos);
/*     */                 break;
/*     */ 
/*     */               
/*     */               case 4:
/* 309 */                 camposSolicitar.put(nombre, "");
/* 310 */                 camposVtolStore.put(nombre, campos);
/*     */                 break;
/*     */ 
/*     */               
/*     */               case 5:
/* 315 */                 camposSolicitar.put(nombre, "");
/* 316 */                 camposVtolStore.put(nombre, campos);
/*     */                 break;
/*     */ 
/*     */               
/*     */               case 6:
/* 321 */                 camposImprimirConE.add(campos);
/*     */                 break;
/*     */ 
/*     */               
/*     */               case 7:
/* 326 */                 camposImprimirSinE.add(campos);
/*     */                 break;
/*     */ 
/*     */               
/*     */               case 8:
/* 331 */                 camposCombo.add(campos);
/* 332 */                 camposVtolStore.put(nombre, campos);
/*     */                 break;
/*     */             } 
/* 335 */             if (nombre.equals("AUTORIZACION")) {
/* 336 */               ticket.getInfoGuga().setLastAuthorizationCodeGuga(dataByField[4]);
/*     */             }
/*     */           } 
/*     */         } 
/* 340 */         ticket.setCamposCombo(camposCombo);
/* 341 */         ticket.setCamposImprimirConE(camposImprimirConE);
/* 342 */         ticket.setCamposImprimirSinE(camposImprimirSinE);
/* 343 */         ticket.setCamposMostrar(camposMostrar);
/* 344 */         ticket.setCamposVtolStore(camposVtolStore);
/* 345 */         ticket.setCamposSolicitar(camposSolicitar);
/* 346 */         OperatorSession session = (OperatorSession)context.get("session");
/* 347 */         session.getSerializedTransaction().setTransaction((Transaction)ticket);
/*     */ 
/*     */         
/* 350 */         if (montos.size() > 0) {
/* 351 */           context.put("amountsListServicesPaymentAndExternalCards", montos);
/*     */         }
/*     */ 
/*     */         
/* 355 */         if (context.get("bankCorrespondentMessageType").equals("1") || (context
/* 356 */           .get("bankCorrespondentMessageType").equals("7") && context
/* 357 */           .get("isGugaResponseAuthorizationOk") == null)) {
/* 358 */           context.put("isGugaResponseAuthorizationOk", Boolean.TRUE);
/*     */         }
/*     */       }
/*     */     
/*     */     }
/*     */     else {
/*     */       
/* 365 */       throw BcBusinessExceptionFactory.create(51038, new String[] { responseMessage });
/*     */     } 
/*     */     
/* 368 */     return null;
/*     */   }
/*     */   
/*     */   private Object deductDataType(String value, String type) {
/*     */     try {
/* 373 */       if (type.equals("0"))
/* 374 */         return new String(value); 
/* 375 */       if (type.equals("1"))
/* 376 */         return new Integer(value); 
/* 377 */       if (type.equals("2") || type.equals("5"))
/* 378 */         return (new DecimalNumber(value)).newScale(2); 
/* 379 */       if (type.equals("3")) {
/* 380 */         SimpleDateFormat date = new SimpleDateFormat("dd/MM/yyyyy");
/*     */         try {
/* 382 */           return date.parse(value);
/* 383 */         } catch (ParseException pa) {
/* 384 */           return new String(value);
/*     */         } 
/* 386 */       }  if (type.equals("4")) {
/* 387 */         SimpleDateFormat hours = new SimpleDateFormat("HH:mm:ss");
/*     */         try {
/* 389 */           return hours.parse(value);
/* 390 */         } catch (ParseException pa) {
/* 391 */           return new String(value);
/*     */         } 
/*     */       } 
/* 394 */       return new String(value);
/*     */     }
/* 396 */     catch (Exception e) {
/* 397 */       return new String(value);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   private void validateGugaCodeResponse(Context context) {
/* 403 */     Integer gugaCodeResponse = new Integer(0);
/* 404 */     gugaCodeResponse = new Integer(context.get("gugaResponseCode").toString());
/*     */     
/* 406 */     if (gugaCodeResponse.intValue() != 0) {
/*     */       
/* 408 */       if ((context.get("bankCorrespondentMessageType").equals("1") || context
/* 409 */         .get("bankCorrespondentMessageType").equals("7")) && (
/* 410 */         gugaCodeResponse.intValue() == 8 || gugaCodeResponse.intValue() == 71 || gugaCodeResponse.intValue() == 72)) {
/* 411 */         context.put("isGugaResponseAuthorizationOk", Boolean.FALSE);
/* 412 */         throw BcBusinessExceptionFactory.create(11526);
/*     */       } 
/*     */ 
/*     */       
/* 416 */       if (gugaCodeResponse.intValue() != 8 || gugaCodeResponse.intValue() != 71 || gugaCodeResponse.intValue() != 72) {
/* 417 */         createWarningMessageByGugaResponse(context);
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private void createWarningMessageByGugaResponse(Context context) {
/* 425 */     String codeReponse = "";
/* 426 */     String gugaMessageError = "";
/*     */     
/* 428 */     if (context.get("gugaResponseCodeDescription") != null) {
/* 429 */       gugaMessageError = "mensaje: " + context.get("gugaResponseCodeDescription").toString();
/*     */     } else {
/* 431 */       gugaMessageError = "Sin mensaje gugga";
/*     */     } 
/*     */     
/* 434 */     if (context.get("gugaResponseCode") != null) {
/* 435 */       codeReponse = " - gugaCode: " + context.get("gugaResponseCode").toString();
/*     */     } else {
/* 437 */       codeReponse = " sin gugaCode";
/*     */     } 
/* 439 */     throw BcBusinessExceptionFactory.create(11528, new Object[] { gugaMessageError, codeReponse });
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void beginGugaInformationForticket(Context context, TicketLiverpool ticket) {
/* 448 */     InfoGuga infG = null;
/*     */     
/* 450 */     if (ticket.getInfoGuga() == null) {
/* 451 */       infG = new InfoGuga();
/*     */     } else {
/* 453 */       infG = ticket.getInfoGuga();
/*     */     } 
/*     */     
/* 456 */     if (context.get("reference") != null) {
/* 457 */       infG.setReference(context.get("reference").toString());
/*     */     }
/*     */     
/* 460 */     if (context.get("selectedServiceObject") != null) {
/* 461 */       ServicioCps serv = null;
/* 462 */       serv = (ServicioCps)context.get("selectedServiceObject");
/*     */       
/* 464 */       if (serv != null) {
/* 465 */         infG.setSelectedService(serv);
/*     */       }
/*     */     } 
/*     */ 
/*     */     
/* 470 */     if (context.get("selectedOptionPaymentOfServicesAndExternalCards") != null) {
/* 471 */       infG.setOperationFlowForGuga(context.get("selectedOptionPaymentOfServicesAndExternalCards").toString());
/*     */     }
/*     */     
/* 474 */     ticket.setInfoGuga(infG);
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessBankCorrespondentResponseRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */