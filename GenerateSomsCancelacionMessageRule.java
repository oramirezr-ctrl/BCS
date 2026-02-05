/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.operations.exceptions.BcBusinessException;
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
/*    */ public class GenerateSomsCancelacionMessageRule
/*    */   extends GenerateVtolStoreMessageRule
/*    */ {
/*    */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/* 28 */     (new ContextAssertions(context)).mandatory("userName", String.class)
/* 29 */       .mandatory("transaction", TicketLiverpool.class)
/* 30 */       .optional("reverseMessage", Boolean.class);
/*    */     
/* 32 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */     
/* 34 */     Boolean reverse = context.getBoolean("reverseMessage", Boolean.FALSE);
/*    */ 
/*    */     
/* 37 */     if (reverse.booleanValue()) {
/* 38 */       vtolStoreMessage.setTipo_mensaje("4");
/*    */     } else {
/* 40 */       vtolStoreMessage.setTipo_mensaje("0");
/*    */     } 
/*    */     
/* 43 */     vtolStoreMessage.setCodigo_trasaccion("97");
/*    */     
/* 45 */     if (ticket.getAdditionalSubType() != null && ticket
/* 46 */       .getAdditionalSubType().is(TransactionSubtypeLiverpool.CANCEL_SALE_SOMS_LLEVA_DEVUELVE)) {
/* 47 */       if (ticket.getSomsOrder() != null && ticket.getSomsOrder().getSomsAccountNumber() != null) {
/* 48 */         vtolStoreMessage
/* 49 */           .setReferencia_ACC(StringUtils.leftPad(ticket.getSomsOrder().getSomsAccountNumber(), 24, "0"));
/*    */       }
/*    */     } else {
/* 52 */       vtolStoreMessage.setReferencia_ACC("1");
/* 53 */       if (ticket.getSomsOrder() != null && ticket.getSomsOrder().getSomsAccountNumber() != null) {
/* 54 */         vtolStoreMessage.setReferencia_ACC(vtolStoreMessage.getReferencia_ACC() + 
/* 55 */             StringUtils.leftPad(ticket.getSomsOrder().getSomsAccountNumber(), 23, "0"));
/*    */       }
/*    */     } 
/*    */     
/* 59 */     ByteArrayOutputStream result = new ByteArrayOutputStream();
/*    */     
/* 61 */     String userName = (String)context.get("userName");
/*    */     
/* 63 */     context.put("vtolStoreCreateEJReverse", Boolean.TRUE);
/*    */     
/*    */     try {
/* 66 */       result.write(PackUtil.getPackedValue(StringUtils.leftPad(userName.toString(), 8, "0"), 4, true));
/* 67 */       result.write(PackUtil.getPackedValue(
/* 68 */             StringUtils.leftPad(ticket.getTransactionID().getTransactionNumber().toString(), 4, "0"), 2, true));
/* 69 */       result.write(PackUtil.getPackedValue(StringUtils.rightPad("", 64, "0"), 32, true));
/* 70 */       vtolStoreMessage.setInfo_gral_t2(result.toByteArray());
/* 71 */     } catch (BcBusinessException e) {
/* 72 */       this.logger.error("Error: " + e, (Throwable)e);
/* 73 */     } catch (IOException e) {
/* 74 */       this.logger.error("Error: " + e, e);
/* 75 */     } catch (Exception e) {
/* 76 */       this.logger.error(e, e);
/*    */     } 
/*    */     
/* 79 */     vtolStoreMessage.setConsecutivo_debito("1");
/*    */     
/* 81 */     super.doItMessage(context, vtolStoreMessage);
/*    */     
/* 83 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateSomsCancelacionMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */