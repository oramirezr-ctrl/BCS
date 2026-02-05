/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GenerateCDIPlanConfirmationMessageRule
/*     */   extends GenerateVtolStoreMessageRule
/*     */ {
/*     */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/*  21 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/*  22 */       .mandatory("userName", String.class)
/*  23 */       .optional("giftsPlanReverse", Boolean.class);
/*     */ 
/*     */     
/*  26 */     if (!isCDIMessageRequired(context)) {
/*  27 */       return null;
/*     */     }
/*  29 */     Boolean reverse = context.getBoolean("giftsPlanReverse", Boolean.FALSE);
/*     */ 
/*     */     
/*  32 */     if (reverse.booleanValue()) {
/*  33 */       vtolStoreMessage.setTipo_mensaje("4");
/*     */     } else {
/*  35 */       vtolStoreMessage.setTipo_mensaje("0");
/*     */     } 
/*     */     
/*  38 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/*     */ 
/*     */ 
/*     */     
/*  42 */     if (ticketLiverpool.getCdiPlan() == null || ticketLiverpool.getCdiPlan().getNumeroTarjetaCDI() == null) {
/*  43 */       return null;
/*     */     }
/*  45 */     vtolStoreMessage.setCodigo_trasaccion("90");
/*     */     
/*  47 */     vtolStoreMessage.setStatusC("00");
/*     */ 
/*     */     
/*  50 */     String numeroTarjetaCDI = ticketLiverpool.getCdiPlan().getNumeroTarjetaCDI();
/*     */     
/*  52 */     if (context.get("numeroTarjetaCDI") != null) {
/*  53 */       numeroTarjetaCDI = (String)context.get("numeroTarjetaCDI");
/*  54 */       ticketLiverpool.getCdiPlan().setNumeroTarjetaCDI(numeroTarjetaCDI);
/*     */     } 
/*     */     
/*  57 */     numeroTarjetaCDI = StringUtils.leftPad(numeroTarjetaCDI, 12, "0");
/*  58 */     vtolStoreMessage.setReferencia_ACC(numeroTarjetaCDI);
/*     */     
/*     */     try {
/*  61 */       vtolStoreMessage.setInfo_gral_t2(createInfoGral2(context));
/*  62 */       vtolStoreMessage.setInfo_gral_t3(createInfoGral3(vtolStoreMessage));
/*  63 */     } catch (Exception e) {
/*  64 */       this.logger.error("Error mensaje mesa de regalos: " + e, e);
/*     */     } 
/*     */     
/*  67 */     vtolStoreMessage.setConsecutivo_debito("1");
/*     */     
/*  69 */     super.doItMessage(context, vtolStoreMessage);
/*     */     
/*  71 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private boolean isCDIMessageRequired(Context context) {
/*  79 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*  84 */     return !ticket.getAdditionalSubType().is(TransactionSubtype.RETURN);
/*     */   }
/*     */ 
/*     */   
/*     */   private byte[] createInfoGral2(Context context) throws Exception {
/*  89 */     int lengthTrack2 = 40;
/*     */     
/*  91 */     String itemsField = StringUtils.rightPad(getSaleItemsPlanConfirmation(context), lengthTrack2 * 2, '0');
/*     */     
/*  93 */     return PackUtil.getPackedValue(itemsField, lengthTrack2, false);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private byte[] createInfoGral3(VtolStoreMessage vtolStoreMessage) throws Exception {
/*     */     int lengthTrack1;
/* 100 */     if (vtolStoreMessage.getCodigo_trasaccion().equals("90")) {
/* 101 */       lengthTrack1 = 101;
/*     */     } else {
/* 103 */       lengthTrack1 = 103;
/*     */     } 
/* 105 */     return StringUtils.rightPad(StringUtils.left(":", lengthTrack1), lengthTrack1, ' ')
/* 106 */       .getBytes("ISO-8859-1");
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateCDIPlanConfirmationMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */