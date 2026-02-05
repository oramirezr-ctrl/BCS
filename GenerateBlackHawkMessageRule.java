/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import java.io.IOException;
/*     */ import java.io.UnsupportedEncodingException;
/*     */ import java.math.BigInteger;
/*     */ import org.apache.commons.lang.CharUtils;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GenerateBlackHawkMessageRule
/*     */   extends GenerateVtolStoreMessageRule
/*     */ {
/*     */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/*  29 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/*  30 */       .mandatory("userName", String.class);
/*     */ 
/*     */     
/*  33 */     StoreLiverpoolOptions _storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  34 */     ItemTicketLiverpool _itemPrepaidcard = (ItemTicketLiverpool)context.get("prepaidCardItem");
/*     */     
/*  36 */     vtolStoreMessage.setTipo_mensaje("0");
/*     */ 
/*     */     
/*  39 */     vtolStoreMessage.setConsecutivo_mensaje(vtolStoreMessage.getConsecutivo_mensaje());
/*     */ 
/*     */     
/*  42 */     if (((ItemLiverpool)_itemPrepaidcard.getItem()).getGroup().equals(_storeOptions.getBiaaniItemGroup())) {
/*  43 */       vtolStoreMessage.setCodigo_trasaccion("88");
/*     */     } else {
/*  45 */       vtolStoreMessage.setCodigo_trasaccion("87");
/*     */     } 
/*     */ 
/*     */     
/*  49 */     vtolStoreMessage.setStatusC("0");
/*     */ 
/*     */     
/*  52 */     DecimalNumber price = _itemPrepaidcard.getItem().getPrice();
/*  53 */     price = price.newScale();
/*  54 */     vtolStoreMessage.setMonto_regular(price.toString().replaceAll("[.|,]", ""));
/*     */ 
/*     */     
/*     */     try {
/*  58 */       vtolStoreMessage.setReferencia_ACC_Bytes(StringUtils.repeat("0", 12).getBytes("UTF-8"));
/*     */ 
/*     */       
/*  61 */       vtolStoreMessage.setInfo_gral_t2(generateInfoGralT2(_itemPrepaidcard));
/*     */ 
/*     */       
/*  64 */       vtolStoreMessage.setInfo_gral_t3(generateInfoGralT3(_itemPrepaidcard));
/*     */     
/*     */     }
/*  67 */     catch (UnsupportedEncodingException e) {
/*  68 */       this.logger.error("GenerateBlackHawkMessageRule - Error:" + e, e);
/*  69 */     } catch (IOException e) {
/*  70 */       this.logger.error("GenerateBlackHawkMessageRule - Error:" + e, e);
/*  71 */     } catch (Exception e) {
/*  72 */       this.logger.error("GenerateBlackHawkMessageRule - Error:" + e, e);
/*     */     } 
/*     */     
/*  75 */     super.doItMessage(context, vtolStoreMessage);
/*     */     
/*  77 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private byte[] generateInfoGralT2(ItemTicketLiverpool item) throws Exception {
/*  88 */     String _code = item.getPrepaidCardCode().substring(12);
/*  89 */     StringBuffer _buf = new StringBuffer();
/*  90 */     ByteArrayOutputStream _response = new ByteArrayOutputStream(38);
/*  91 */     BigInteger _bi = new BigInteger(_code);
/*     */     
/*  93 */     for (int i = 0; i < _bi.toString().length(); i++) {
/*  94 */       _buf.append("0").append(_bi.toString().charAt(i));
/*     */     }
/*     */     
/*  97 */     String track2 = _buf.toString();
/*  98 */     track2 = new String(PackUtil.getPackedValue(track2, 38, false));
/*     */     
/* 100 */     byte[] aux = { 13, 4, 9, 1 };
/* 101 */     track2 = track2 + new String(aux);
/*     */     
/* 103 */     _response.write((byte)(track2.length() + 1));
/*     */     
/*     */     try {
/* 106 */       _response.write(StringUtils.rightPad(track2, 37).getBytes("UTF-8"));
/* 107 */     } catch (IOException e) {
/* 108 */       this.logger.error("generateInfoGralT2 - Error:" + e, e);
/*     */     } 
/*     */     
/* 111 */     return _response.toByteArray();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private byte[] generateInfoGralT3(ItemTicketLiverpool item) throws Exception {
/* 122 */     ByteArrayOutputStream _response = new ByteArrayOutputStream(38);
/* 123 */     _response.write(PackUtil.getPackedValue(item.getPrepaidCardCode(), 16, true));
/* 124 */     _response.write(StringUtils.leftPad("", 87, CharUtils.toString('ÿ')).getBytes("ISO-8859-1"));
/* 125 */     return _response.toByteArray();
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateBlackHawkMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */