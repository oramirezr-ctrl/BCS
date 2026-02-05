/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*    */ import com.synthesis.bridge.bcore.operations.base.Rule;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class GenerateSomsMessageRule
/*    */   extends GenerateVtolStoreMessageRule
/*    */   implements Rule
/*    */ {
/*    */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/* 22 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/* 23 */       .mandatory("userName", String.class)
/* 24 */       .optional("transactionSubtype", TransactionSubtype.class);
/*    */ 
/*    */     
/* 27 */     vtolStoreMessage.setTipo_mensaje("0");
/*    */ 
/*    */     
/* 30 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */ 
/*    */     
/* 33 */     if (ticket != null) {
/* 34 */       if (ticket.getSomsOrder() != null) {
/* 35 */         vtolStoreMessage.setReferencia_ACC(ticket.getSomsOrder().getSomsAccountNumber());
/* 36 */       } else if (ticket.getOmsBTOrder() != null) {
/* 37 */         vtolStoreMessage.setReferencia_ACC(ticket.getOmsBTOrder());
/*    */       } 
/*    */     }
/*    */ 
/*    */     
/* 42 */     TransactionSubtype subtype = null;
/*    */     
/* 44 */     if (context.get("transactionSubtype") != null) {
/* 45 */       subtype = (TransactionSubtype)context.get("transactionSubtype");
/* 46 */     } else if (ticket != null && ticket.getAdditionalSubType() != null) {
/* 47 */       subtype = ticket.getAdditionalSubType();
/*    */     } 
/*    */     
/* 50 */     Boolean isReturnHipotecaVerdeWithoutSoms = context.getBoolean("isReturnHipotecaVerdeWithoutSoms", Boolean.FALSE);
/*    */     
/* 52 */     ticket.setTrxHipotecaVerdeWhitoutSoms(isReturnHipotecaVerdeWithoutSoms.booleanValue());
/*    */     
/* 54 */     if (Boolean.TRUE.equals(isReturnHipotecaVerdeWithoutSoms)) {
/* 55 */       return null;
/*    */     }
/* 57 */     if (subtype != null) {
/* 58 */       if (subtype == TransactionSubtypeLiverpool.SALE_SOMS || subtype == TransactionSubtypeLiverpool.SALE_SOMS_LLEVA_DEVUELVE || subtype == TransactionSubtypeLiverpool.SALE_CREACION_ORDEN) {
/*    */ 
/*    */         
/* 61 */         vtolStoreMessage.setCodigo_trasaccion("93");
/* 62 */       } else if (subtype == TransactionSubtypeLiverpool.REFUND_SOMS || subtype == TransactionSubtypeLiverpool.REFUND_SOMS_LLEVA_DEVUELVE || subtype == TransactionSubtypeLiverpool.REFUND_HIPOTECA_VERDE) {
/*    */ 
/*    */         
/* 65 */         vtolStoreMessage.setCodigo_trasaccion("95");
/*    */       } 
/*    */     }
/*    */     
/* 69 */     if ((subtype == TransactionSubtypeLiverpool.SALE_OMS && "3"
/* 70 */       .equals(context.get("tipoOMS"))) || (ticket
/* 71 */       .getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MARKETPLACE) && ticket
/* 72 */       .isTrxOmsMkp()) || subtype == TransactionSubtypeLiverpool.SALE_MARKETPLACE_TRANSACTION)
/*    */     {
/* 74 */       vtolStoreMessage.setCodigo_trasaccion("93");
/*    */     }
/*    */ 
/*    */     
/* 78 */     Integer storeCode = Integer.valueOf(ticket.getStoreCode());
/* 79 */     String store = StringUtils.leftPad(storeCode.toString(), 3, "0");
/*    */     
/* 81 */     StoreLiverpoolOptions slo = (StoreLiverpoolOptions)context.get("storeOptions");
/*    */ 
/*    */ 
/*    */     
/* 85 */     store = Util.getStoreCodeInfoGral(store, slo.isTienda4DigitosInfoGralTerminos());
/* 86 */     this.logger.debug("store Info_Gral_Terminos: " + store);
/*    */ 
/*    */     
/* 89 */     String userName = (String)context.get("userName");
/* 90 */     String operator = StringUtils.leftPad(userName, 8, "0");
/*    */     
/* 92 */     vtolStoreMessage.setInfo_gral_terminos(StringUtils.rightPad(operator + store, 15, "0"));
/*    */     
/* 94 */     vtolStoreMessage.setConsecutivo_debito("1");
/*    */     
/* 96 */     super.doItMessage(context, vtolStoreMessage);
/*    */     
/* 98 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateSomsMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */