/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*    */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ import java.io.IOException;
/*    */ import org.apache.commons.lang.CharUtils;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class GenerateOpticaConfirmationMessageRule
/*    */   extends GenerateVtolStoreMessageRule
/*    */ {
/*    */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/* 26 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/* 27 */       .mandatory("userName", String.class);
/*    */     
/* 29 */     Boolean reverse = context.getBoolean("opticaReverse", Boolean.FALSE);
/*    */ 
/*    */     
/* 32 */     vtolStoreMessage.setTipo_mensaje("0");
/* 33 */     if (reverse.booleanValue()) {
/* 34 */       vtolStoreMessage.setTipo_mensaje("4");
/*    */     }
/*    */     
/* 37 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */ 
/*    */     
/* 40 */     TransactionSubtype subtype = ticket.getAdditionalSubType();
/*    */     
/* 42 */     if (subtype.is(TransactionSubtypeLiverpool.SALE_OPTICA)) {
/* 43 */       vtolStoreMessage.setCodigo_trasaccion("73");
/* 44 */     } else if (subtype.is(TransactionSubtypeLiverpool.REFUND_OPTICA)) {
/* 45 */       vtolStoreMessage.setCodigo_trasaccion("75");
/*    */     } 
/*    */ 
/*    */     
/* 49 */     DecimalNumber total = ticket.getTotal().abs().newScale(2);
/* 50 */     vtolStoreMessage.setMonto_regular(total.toString().replaceAll("[.|,]", ""));
/*    */ 
/*    */     
/* 53 */     vtolStoreMessage.setReferencia_ACC(ticket.getOpticaAccountNumber());
/*    */ 
/*    */ 
/*    */ 
/*    */     
/* 58 */     Integer storeCode = Integer.valueOf(ticket.getStoreCode());
/* 59 */     String store = StringUtils.leftPad(storeCode.toString(), 4, "0");
/*    */ 
/*    */     
/* 62 */     String userName = (String)context.get("userName");
/* 63 */     String operator = StringUtils.repeat("0", 8);
/*    */     
/* 65 */     if (userName != null) {
/* 66 */       operator = StringUtils.leftPad(userName, 8);
/*    */     }
/*    */     
/* 69 */     StoreLiverpoolOptions slo = (StoreLiverpoolOptions)context.get("storeOptions");
/*    */ 
/*    */     
/* 72 */     store = Util.getStoreCodeInfoGral(store, slo.isTienda4DigitosInfoGralTerminos());
/*    */     
/* 74 */     vtolStoreMessage.setInfo_gral_terminos(StringUtils.rightPad(operator + store, 15, "0"));
/*    */ 
/*    */ 
/*    */     
/* 78 */     try { if (!subtype.is(TransactionSubtypeLiverpool.REFUND_OPTICA)) {
/* 79 */         vtolStoreMessage.setInfo_gral_t2(createItemList(ticket.getItems(), vtolStoreMessage.getTipo_mensaje(), ticket, 140, subtype));
/* 80 */         vtolStoreMessage.setInfo_gral_t3("".getBytes());
/*    */       } else {
/* 82 */         String fillStringOne = CharUtils.toString('\001');
/* 83 */         String fillStringTwo = CharUtils.toString(false);
/* 84 */         String gralT2 = fillStringOne + StringUtils.repeat(fillStringTwo, 37);
/* 85 */         vtolStoreMessage.setInfo_gral_t2(gralT2.getBytes("ISO-8859-1"));
/* 86 */         vtolStoreMessage.setInfo_gral_t3(null);
/*    */       }  }
/* 88 */     catch (IOException iOException) {  }
/* 89 */     catch (Exception exception) {}
/*    */ 
/*    */     
/* 92 */     vtolStoreMessage.setConsecutivo_debito("1");
/*    */     
/* 94 */     super.doItMessage(context, vtolStoreMessage);
/*    */     
/* 96 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateOpticaConfirmationMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */