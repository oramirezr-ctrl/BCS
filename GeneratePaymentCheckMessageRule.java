/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*    */ import java.io.ByteArrayOutputStream;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class GeneratePaymentCheckMessageRule
/*    */   extends GenerateVtolStoreMessageRule
/*    */ {
/*    */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/* 20 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/* 21 */       .mandatory("userName", String.class);
/*    */     
/* 23 */     vtolStoreMessage.setTipo_mensaje("0");
/*    */     
/* 25 */     DecimalNumber totalCheckPayment = (DecimalNumber)context.get("paymentAmount");
/*    */     
/* 27 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */     
/* 29 */     vtolStoreMessage.setCodigo_trasaccion("00");
/*    */     
/* 31 */     vtolStoreMessage.setMonto_regular(totalCheckPayment.toString().replaceAll("[,|.]", ""));
/*    */     
/* 33 */     vtolStoreMessage.setReferencia_ACC(StringUtils.leftPad((String)context.get("checkTypeOfWriting"), 12, "0"));
/*    */     
/* 35 */     vtolStoreMessage.setInfo_gral_terminos(StringUtils.rightPad("", 15, '0'));
/*    */     
/*    */     try {
/* 38 */       ByteArrayOutputStream write23 = new ByteArrayOutputStream();
/*    */       
/* 40 */       write23.write(PackUtil.getPackedValue(StringUtils.leftPad((String)context.get("userName"), 4, "0"), 4, true));
/*    */       
/* 42 */       write23.write(PackUtil.getPackedValue(StringUtils.leftPad(String.valueOf(ticket.getTransactionID().getTransactionNumber()), 2, '0'), 2, true));
/*    */       
/* 44 */       write23.write(PackUtil.getPackedValue(((String)context.get("checkAccountNumber")).length(), 1, true));
/*    */       
/* 46 */       write23.write(PackUtil.getPackedValue(StringUtils.rightPad((String)context.get("checkAccountNumber"), 62), 31, false));
/*    */       
/* 48 */       vtolStoreMessage.setInfo_gral_t2(write23.toByteArray());
/* 49 */     } catch (Exception e) {
/* 50 */       this.logger.error("error: " + e, e);
/*    */     } 
/* 52 */     vtolStoreMessage.setConsecutivo_debito("1");
/*    */     
/* 54 */     super.doItMessage(context, vtolStoreMessage);
/*    */     
/* 56 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GeneratePaymentCheckMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */