/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.PuntosBancomerDTO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.PuntosMasterCardDTO;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ 
/*    */ 
/*    */ public class SaveCardPointsContextRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 16 */     OperatorSession session = (OperatorSession)context.get("session");
/*    */ 
/*    */     
/* 19 */     PuntosBancomerDTO puntosBancomerDTO = (PuntosBancomerDTO)context.get("puntosBancomerDto");
/* 20 */     if (puntosBancomerDTO != null) {
/* 21 */       DecimalNumber saldo = new DecimalNumber(DecimalNumber.ZERO);
/* 22 */       saldo = saldo.add(puntosBancomerDTO.getSaldoPesos());
/* 23 */       if (puntosBancomerDTO.getSaldoDispExpPesos() != null) {
/* 24 */         saldo = saldo.add(puntosBancomerDTO.getSaldoDispExpPesos());
/*    */       }
/*    */       
/* 27 */       if (saldo.doubleValue() <= 0.0D) {
/*    */         
/* 29 */         Util.cleanSerialized(session, false, false);
/* 30 */         return null;
/*    */       } 
/*    */     } 
/*    */     
/* 34 */     PuntosMasterCardDTO puntosMasterCardDTO = (PuntosMasterCardDTO)context.get("puntosMasterCardDto");
/* 35 */     if (puntosMasterCardDTO != null) {
/* 36 */       DecimalNumber saldo = new DecimalNumber(DecimalNumber.ZERO);
/* 37 */       saldo = saldo.add(puntosMasterCardDTO.getSaldoPesos());
/*    */       
/* 39 */       if (saldo.doubleValue() <= 0.0D) {
/*    */         
/* 41 */         Util.cleanSerialized(session, false, false);
/* 42 */         return null;
/*    */       } 
/*    */     } 
/*    */     
/* 46 */     saveCardPuntosBancomer(session, context);
/* 47 */     saveCardPuntosMasterCard(session, context);
/*    */     
/* 49 */     return null;
/*    */   }
/*    */   
/*    */   private void saveCardPuntosBancomer(OperatorSession session, Context context) {
/* 53 */     session.getSerializedOptions().set("searchPuntosBancomer", context
/* 54 */         .get("searchPuntosBancomer"));
/*    */ 
/*    */     
/* 57 */     session.getSerializedOptions().set("puntosBancomerDto", context
/* 58 */         .get("puntosBancomerDto"));
/*    */   }
/*    */   
/*    */   private void saveCardPuntosMasterCard(OperatorSession session, Context context) {
/* 62 */     session.getSerializedOptions().set("searchPuntosMasterCard", context
/* 63 */         .get("searchPuntosMasterCard"));
/*    */ 
/*    */     
/* 66 */     session.getSerializedOptions().set("puntosMasterCardDto", context
/* 67 */         .get("puntosMasterCardDto"));
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\SaveCardPointsContextRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */