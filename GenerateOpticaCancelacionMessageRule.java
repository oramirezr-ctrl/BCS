/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*    */ import com.synthesis.bridge.bcore.operations.exceptions.BcBusinessException;
/*    */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*    */ import java.io.ByteArrayOutputStream;
/*    */ import java.io.IOException;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class GenerateOpticaCancelacionMessageRule
/*    */   extends GenerateVtolStoreMessageRule
/*    */ {
/*    */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/* 31 */     (new ContextAssertions(context)).mandatory("userName", String.class)
/* 32 */       .mandatory("transaction", TicketLiverpool.class)
/* 33 */       .optional("reverseMessage", Boolean.class);
/*    */     
/* 35 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */     
/* 37 */     Boolean reverse = context.getBoolean("reverseMessage", Boolean.FALSE);
/*    */ 
/*    */     
/* 40 */     if (reverse.booleanValue()) {
/* 41 */       vtolStoreMessage.setTipo_mensaje("4");
/*    */     } else {
/* 43 */       vtolStoreMessage.setTipo_mensaje("0");
/*    */     } 
/*    */ 
/*    */     
/* 47 */     TransactionSubtype subtype = ticket.getAdditionalSubType();
/*    */     
/* 49 */     if (subtype.is(TransactionSubtypeLiverpool.SALE_NORMAL)) {
/* 50 */       vtolStoreMessage.setCodigo_trasaccion("76");
/*    */     } else {
/* 52 */       vtolStoreMessage.setCodigo_trasaccion("77");
/*    */     } 
/*    */     
/* 55 */     DecimalNumber total = DecimalNumber.ZERO;
/*    */     
/* 57 */     if (!subtype.is(TransactionSubtypeLiverpool.SALE_NORMAL)) {
/* 58 */       total = ticket.getTotal().newScale();
/* 59 */       vtolStoreMessage.setMonto_regular(total.newScale().toString().replaceAll("[.|,]", ""));
/*    */     } 
/*    */ 
/*    */     
/* 63 */     vtolStoreMessage.setReferencia_ACC(ticket.getOpticaAccountNumber());
/*    */     
/* 65 */     String userName = (String)context.get("userName");
/* 66 */     ByteArrayOutputStream result = new ByteArrayOutputStream();
/*    */     
/*    */     try {
/* 69 */       result.write(PackUtil.getPackedValue(StringUtils.leftPad(userName.toString(), 8, "0"), 4, true));
/* 70 */       result.write(PackUtil.getPackedValue(
/* 71 */             StringUtils.leftPad(ticket.getTransactionID().getTransactionNumber().toString(), 4, "0"), 2, true));
/* 72 */       result.write(PackUtil.getPackedValue(StringUtils.rightPad("", 64, "0"), 32, true));
/* 73 */       vtolStoreMessage.setInfo_gral_t2(result.toByteArray());
/* 74 */     } catch (BcBusinessException e) {
/* 75 */       this.logger.error("Error: " + e, (Throwable)e);
/* 76 */     } catch (IOException e) {
/* 77 */       this.logger.error("Error: " + e, e);
/* 78 */     } catch (Exception e) {
/* 79 */       this.logger.error(e, e);
/*    */     } 
/* 81 */     super.doItMessage(context, vtolStoreMessage);
/*    */     
/* 83 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateOpticaCancelacionMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */