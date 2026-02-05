/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.operations.base.Rule;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class GenerateVentaEmpleadoMessageRule
/*    */   extends GenerateVtolStoreMessageRule
/*    */   implements Rule
/*    */ {
/*    */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/* 19 */     TicketLiverpool transaction = (TicketLiverpool)context.get("transaction");
/* 20 */     vtolStoreMessage.setTipo_mensaje("0");
/* 21 */     vtolStoreMessage.setCodigo_trasaccion("15");
/* 22 */     vtolStoreMessage.setReferencia_ACC(transaction.getEmployee().getAccount());
/* 23 */     vtolStoreMessage.setConsecutivo_debito("1");
/* 24 */     super.doItMessage(context, vtolStoreMessage);
/* 25 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateVentaEmpleadoMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */