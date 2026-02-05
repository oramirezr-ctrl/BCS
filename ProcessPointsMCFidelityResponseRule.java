/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import ar.com.retailsolutions.common.util.Base64;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.PuntosMasterCardDTO;
/*     */ import java.util.ArrayList;
/*     */ import java.util.HashMap;
/*     */ import java.util.Map;
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ProcessPointsMCFidelityResponseRule
/*     */   extends ProcessMessageAbstractRule
/*     */ {
/*     */   static Class array$B;
/*     */   
/*     */   protected String doIt(Context context) {
/*  23 */     (new ContextAssertions(context)).optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B);
/*     */ 
/*     */     
/*  26 */     byte[] response = (byte[])context.get("vtolStoreResponse");
/*  27 */     logger.debug("responsePoints B24:" + Base64.encodeBytes(response));
/*  28 */     int responseCode = (new Integer(ProcessMessageAbstractRule.getResponseCode(response))).intValue();
/*     */ 
/*     */     
/*  31 */     String responseMessage = ProcessMessageAbstractRule.getResponseValue(response);
/*     */     
/*  33 */     Map responseMap = new HashMap();
/*     */     
/*  35 */     boolean searchPuntosMasterCard = context.getBool("searchPuntosMasterCard", false);
/*     */     
/*  37 */     if (responseCode != 1 && searchPuntosMasterCard) {
/*  38 */       ArrayList resp = new ArrayList();
/*  39 */       resp.add(responseMessage);
/*  40 */       throw BcBusinessExceptionFactory.create(51434, resp
/*  41 */           .toArray());
/*     */     } 
/*     */     
/*  44 */     if (responseCode == 9 || responseCode == 4 || responseCode == 7) {
/*     */       
/*  46 */       context.put("rejectedTransaction", Boolean.TRUE);
/*  47 */     } else if (responseCode == 1) {
/*  48 */       getPuntosMasterCard(context, response, searchPuntosMasterCard, responseMap);
/*  49 */       logger.debug("authorizationCodeCxt" + context.get("authorizationCode"));
/*  50 */       logger.debug("authorizationCode" + responseMap.get("authorizationCode"));
/*  51 */       responseMap.put("pinpadResponseCode", "00");
/*  52 */       responseMap.put("authorizationType", "ONLINE");
/*  53 */     } else if (responseCode == 2) {
/*  54 */       ArrayList resp = new ArrayList();
/*  55 */       resp.add(new Integer(responseCode));
/*  56 */       resp.add(responseMessage);
/*  57 */       throw BcBusinessExceptionFactory.create(11013, resp.toArray());
/*     */     } 
/*     */     
/*  60 */     context.put("cardPaymentResponseMap", responseMap);
/*     */     
/*  62 */     return null;
/*     */   }
/*     */   
/*     */   private void getPuntosMasterCard(Context context, byte[] response, boolean searchPuntosMasterCard, Map responseMap) {
/*  66 */     PuntosMasterCardDTO puntosMasterCardDTO = new PuntosMasterCardDTO();
/*  67 */     if (context.get("puntosMasterCardDto") != null) {
/*  68 */       puntosMasterCardDTO = (PuntosMasterCardDTO)context.get("puntosMasterCardDto");
/*  69 */       puntosMasterCardDTO.setSaldoConsultaPesos(puntosMasterCardDTO.getSaldoPesos());
/*  70 */       puntosMasterCardDTO.setSaldoAnteriorPuntos(puntosMasterCardDTO.getSaldoPuntos());
/*     */     } 
/*     */     
/*  73 */     DecimalNumber saldo = DecimalNumber.ZERO;
/*     */     try {
/*  75 */       String responseMC = getValue(response, 69, 167);
/*  76 */       logger.debug("responseMC:" + responseMC);
/*     */ 
/*     */       
/*  79 */       String balancePoints = getValue(response, 105, 15);
/*  80 */       logger.debug("balancePoints:" + balancePoints);
/*     */       try {
/*  82 */         puntosMasterCardDTO.setSaldoPuntos((new DecimalNumber(balancePoints, 2)).toString());
/*  83 */       } catch (Exception e) {
/*  84 */         logger.debug("balancePoints:" + balancePoints);
/*  85 */         logger.debug("Error en balancePoints:" + e, e);
/*     */       } 
/*     */ 
/*     */       
/*  89 */       String pointsMoney = getValue(response, 120, 12);
/*  90 */       logger.debug("pointsMoney:" + pointsMoney);
/*     */       try {
/*  92 */         saldo = new DecimalNumber(pointsMoney, 2);
/*  93 */       } catch (Exception e) {
/*  94 */         logger.error("pointsMoney:" + pointsMoney);
/*  95 */         logger.error("Error en pointsMoney:" + e, e);
/*     */       } 
/*     */       
/*  98 */       String id = getValue(response, 132, 14);
/*  99 */       logger.debug("id:" + id);
/* 100 */       responseMap.put("authorizationCode", id.replaceFirst("^0*", ""));
/* 101 */       context.put("authorizationCode", id.replaceFirst("^0*", ""));
/*     */       
/* 103 */       String dischargedPoints = getValue(response, 148, 15);
/* 104 */       logger.debug("dischargedPoints:" + dischargedPoints);
/* 105 */       puntosMasterCardDTO.setSaldoRedimidoPuntos(dischargedPoints);
/*     */       
/* 107 */       puntosMasterCardDTO.setSaldoPesos(saldo);
/*     */       
/* 109 */       InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/* 110 */       puntosMasterCardDTO.setAccount(inputDTO.getAccount());
/* 111 */       puntosMasterCardDTO.setPuntosMasterCardPayed(context.getBool("puntosMasterCardAccepted", false));
/* 112 */     } catch (Throwable th) {
/* 113 */       logger.error("Error obteniendo puntos Master Card:" + th, th);
/*     */     } 
/*     */     
/* 116 */     context.put("puntosMasterCardDto", puntosMasterCardDTO);
/*     */     
/* 118 */     if (searchPuntosMasterCard && saldo.lessOrEqual(DecimalNumber.ZERO))
/* 119 */       throw BcBusinessExceptionFactory.create(11429); 
/*     */   }
/*     */   
/*     */   static Class class$(String x0) {
/*     */     try {
/*     */       return Class.forName(x0);
/*     */     } catch (ClassNotFoundException classNotFoundException) {
/*     */       throw (new NoClassDefFoundError()).initCause(classNotFoundException);
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessPointsMCFidelityResponseRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */