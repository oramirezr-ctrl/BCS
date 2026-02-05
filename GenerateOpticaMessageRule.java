/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*    */ import com.synthesis.bridge.bcore.operations.base.Rule;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ 
/*    */ 
/*    */ public class GenerateOpticaMessageRule
/*    */   extends GenerateVtolStoreMessageRule
/*    */   implements Rule
/*    */ {
/*    */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/* 20 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/* 21 */       .mandatory("userName", String.class)
/* 22 */       .mandatory("transactionSubtype", TransactionSubtype.class);
/*    */ 
/*    */     
/* 25 */     Boolean reverse = context.getBoolean("opticaReverse", Boolean.FALSE);
/*    */ 
/*    */     
/* 28 */     if (reverse.booleanValue()) {
/* 29 */       vtolStoreMessage.setTipo_mensaje("4");
/*    */     } else {
/* 31 */       vtolStoreMessage.setTipo_mensaje("0");
/*    */     } 
/*    */ 
/*    */     
/* 35 */     TransactionSubtype subtype = (TransactionSubtype)context.get("transactionSubtype");
/*    */     
/* 37 */     if (subtype == TransactionSubtypeLiverpool.SALE_OPTICA) {
/* 38 */       vtolStoreMessage.setCodigo_trasaccion("72");
/* 39 */     } else if (subtype == TransactionSubtypeLiverpool.REFUND_OPTICA) {
/* 40 */       vtolStoreMessage.setCodigo_trasaccion("74");
/*    */     } 
/*    */ 
/*    */     
/* 44 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/* 45 */     vtolStoreMessage.setReferencia_ACC(ticket.getOpticaAccountNumber());
/*    */     
/*    */     try {
/* 48 */       vtolStoreMessage.setInfo_gral_t3(PackUtil.getPackedValue(StringUtils.leftPad("", 206, "0"), 103, true));
/* 49 */     } catch (Exception exception) {}
/*    */ 
/*    */ 
/*    */     
/* 53 */     super.doItMessage(context, vtolStoreMessage);
/*    */     
/* 55 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateOpticaMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */