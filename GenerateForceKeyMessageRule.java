/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.TerminalLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*    */ import java.io.ByteArrayOutputStream;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class GenerateForceKeyMessageRule
/*    */   extends GenerateVtolStoreMessageRule
/*    */ {
/*    */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/* 19 */     vtolStoreMessage.setMessage(new ByteArrayOutputStream(1024));
/*    */     
/* 21 */     TerminalLiverpoolOptions terminalOptions = (TerminalLiverpoolOptions)context.get("terminalOptions");
/* 22 */     vtolStoreMessage.setTipo_mensaje("0");
/* 23 */     vtolStoreMessage.setIndicadores_1(StringUtils.leftPad("", 6, "0"));
/* 24 */     context.put("paymentAmount", DecimalNumber.ZERO);
/* 25 */     context.put("cardPaymentPinpadReverseForty", Boolean.FALSE);
/*    */     
/* 27 */     vtolStoreMessage.setConsecutivo_mensaje("1");
/* 28 */     vtolStoreMessage.setCodigo_trasaccion("69");
/*    */     
/* 30 */     super.doItMessage(context, vtolStoreMessage);
/*    */     
/* 32 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateForceKeyMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */