/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.PaymentTransaction;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.io.IOException;
/*     */ import java.util.Iterator;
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
/*     */ public class GenerateSomsConfirmationMessageRule
/*     */   extends GenerateVtolStoreMessageRule
/*     */ {
/*     */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/*  31 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/*  32 */       .mandatory("userName", String.class)
/*  33 */       .optional("somsReverse", Boolean.class);
/*     */     
/*  35 */     Boolean reverse = context.getBoolean("somsReverse", Boolean.FALSE);
/*     */ 
/*     */     
/*  38 */     if (reverse.booleanValue()) {
/*  39 */       vtolStoreMessage.setTipo_mensaje("4");
/*     */     } else {
/*  41 */       vtolStoreMessage.setTipo_mensaje("0");
/*     */     } 
/*     */ 
/*     */     
/*  45 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */     
/*  47 */     if (ticket != null) {
/*  48 */       if (ticket.getSomsOrder() != null) {
/*  49 */         vtolStoreMessage.setReferencia_ACC(ticket.getSomsOrder().getSomsAccountNumber());
/*  50 */       } else if (ticket.getOmsBTOrder() != null) {
/*  51 */         vtolStoreMessage.setReferencia_ACC(ticket.getOmsBTOrder());
/*     */       } 
/*     */     }
/*     */ 
/*     */     
/*  56 */     TransactionSubtype subtype = ticket.getAdditionalSubType();
/*     */     
/*  58 */     if (subtype.is(TransactionSubtypeLiverpool.SALE_SOMS_LLEVA_DEVUELVE) && 
/*  59 */       ticket.getTicketLlevaDevuelve() != null && ticket.getTicketLlevaDevuelve().getSomsOrder() != null) {
/*  60 */       vtolStoreMessage
/*  61 */         .setReferencia_ACC(ticket.getTicketLlevaDevuelve().getSomsOrder().getSomsAccountNumber());
/*     */     }
/*     */ 
/*     */     
/*  65 */     if (subtype.is(TransactionSubtypeLiverpool.SALE_SOMS) || subtype
/*  66 */       .is(TransactionSubtypeLiverpool.SALE_CREACION_ORDEN) || subtype
/*  67 */       .is(TransactionSubtypeLiverpool.SALE_SOMS_LLEVA_DEVUELVE)) {
/*  68 */       vtolStoreMessage.setCodigo_trasaccion("94");
/*  69 */     } else if (subtype.is(TransactionSubtypeLiverpool.REFUND_SOMS) || subtype
/*  70 */       .is(TransactionSubtypeLiverpool.REFUND_SOMS_LLEVA_DEVUELVE) || subtype
/*  71 */       .is(TransactionSubtypeLiverpool.REFUND_HIPOTECA_VERDE)) {
/*  72 */       vtolStoreMessage.setCodigo_trasaccion("96");
/*     */     } 
/*     */     
/*  75 */     this.logger.debug("Codigo de Transaccion: " + vtolStoreMessage.getCodigo_trasaccion());
/*     */     
/*  77 */     if (ticket.getGiftsPlan() != null && ticket.getGiftsPlan().getTypePlan() != null && ticket
/*  78 */       .getGiftsPlan().getTypePlan().equals("4"))
/*     */     {
/*  80 */       vtolStoreMessage.setCodigo_trasaccion("94");
/*     */     }
/*     */     
/*  83 */     if (subtype.is(TransactionSubtypeLiverpool.SALE_MARKETPLACE_TRANSACTION) || (subtype
/*  84 */       .is(TransactionSubtypeLiverpool.SALE_MARKETPLACE) && ticket
/*  85 */       .isTrxOmsMkp())) {
/*  86 */       vtolStoreMessage.setCodigo_trasaccion("94");
/*     */     }
/*  88 */     if (subtype == TransactionSubtypeLiverpool.SALE_OMS && "3"
/*  89 */       .equals(context.get("tipoOMS"))) {
/*  90 */       vtolStoreMessage.setCodigo_trasaccion("94");
/*     */     }
/*     */     
/*  93 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */     
/*  95 */     DecimalNumber total = ticket.getTotal().abs().newScale(2);
/*  96 */     vtolStoreMessage.setMonto_regular(total.toString().replaceAll("[.|,]", ""));
/*     */ 
/*     */     
/*  99 */     Integer storeCode = Integer.valueOf(ticket.getStoreCode());
/* 100 */     String store = StringUtils.leftPad(storeCode.toString(), 3, "0");
/*     */     
/* 102 */     StoreLiverpoolOptions slo = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 108 */     String userName = (String)context.get("userName");
/* 109 */     String operator = StringUtils.leftPad(userName, 8, "0");
/*     */     
/* 111 */     String indicadorHV = "0";
/*     */ 
/*     */     
/* 114 */     if (ticket != null && ticket.getPayments() != null) {
/* 115 */       Iterator k = ticket.getPayments().iterator();
/*     */       
/* 117 */       while (k.hasNext()) {
/* 118 */         PaymentTransaction paymentTransaction = k.next();
/* 119 */         if (paymentTransaction.getAdditionalData().get("returnHipotecaVerdeSelected") != null) {
/* 120 */           indicadorHV = "1";
/*     */         }
/*     */       } 
/*     */     } 
/*     */     
/* 125 */     String indicador = indicadorHV;
/*     */ 
/*     */     
/* 128 */     if (ticket.isTrxOms()) {
/* 129 */       if (indicadorHV.equals("1")) {
/* 130 */         indicador = "3";
/*     */       } else {
/* 132 */         indicador = "2";
/*     */       } 
/*     */     }
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 139 */     store = Util.getStoreCodeInfoGral(store, slo.isTienda4DigitosInfoGralTerminos());
/* 140 */     this.logger.debug("store Info_Gral_Terminos: " + store);
/* 141 */     vtolStoreMessage.setInfo_gral_terminos(StringUtils.rightPad(operator + store + indicador, 15, "0"));
/*     */ 
/*     */     
/*     */     try {
/* 145 */       vtolStoreMessage.setInfo_gral_t2(
/* 146 */           createItemList(ticket.getItemsWithoutAnnulled(), vtolStoreMessage.getTipo_mensaje(), ticket, 37, null));
/* 147 */     } catch (IOException e) {
/* 148 */       this.logger.error(e, e);
/* 149 */     } catch (Exception e) {
/* 150 */       this.logger.error(e, e);
/*     */     } 
/*     */ 
/*     */     
/* 154 */     if (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_SOMS) && ticket.getGiftsPlan() != null) {
/*     */       try {
/* 156 */         vtolStoreMessage.setInfo_gral_t3(createNamesMessage(ticket));
/* 157 */       } catch (Exception e) {
/* 158 */         this.logger.error("Error mensaje soms mesa de regalos: " + e, e);
/*     */       } 
/*     */     }
/*     */     
/* 162 */     vtolStoreMessage.setConsecutivo_debito("1");
/*     */     
/* 164 */     super.doItMessage(context, vtolStoreMessage);
/*     */     
/* 166 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private byte[] createNamesMessage(TicketLiverpool ticket) throws Exception {
/* 174 */     String info = "";
/* 175 */     char fillChar = ' ';
/* 176 */     String email = ticket.getGiftsPlan().getEmail();
/* 177 */     if (email == null) {
/* 178 */       email = "";
/*     */     }
/* 180 */     String fatherSurname = ticket.getGiftsPlan().getFatherSurname();
/* 181 */     String motherSurname = ticket.getGiftsPlan().getMotherSurname();
/* 182 */     String name = ticket.getGiftsPlan().getName();
/*     */ 
/*     */     
/* 185 */     if (!StringUtils.isAlphaSpace(fatherSurname) || !StringUtils.isAlphaSpace(motherSurname) || 
/* 186 */       !StringUtils.isAlphaSpace(name)) {
/* 187 */       throw BcBusinessExceptionFactory.create(11017, new Object[0]);
/*     */     }
/* 189 */     info = fatherSurname + ":" + motherSurname + ":" + name + ":::" + email + ":";
/*     */     
/* 191 */     return StringUtils.rightPad(StringUtils.left(info, 103), 103, fillChar)
/* 192 */       .getBytes("ISO-8859-1");
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateSomsConfirmationMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */