/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.InfoTransaction;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionDevProsa;
/*    */ import java.util.Iterator;
/*    */ import java.util.List;
/*    */ import org.apache.log4j.Logger;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidateReturnProsaInfoTransactionRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 20 */   public static final Logger logger = Logger.getLogger(ValidateReturnProsaInfoTransactionRule.class);
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   protected String doIt(Context context) {
/* 26 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */ 
/*    */     
/* 29 */     boolean isTarjetaEncontrada = false;
/*    */     
/* 31 */     DecimalNumber montoPago = (DecimalNumber)context.get("paymentAmount");
/* 32 */     String tarjeta = (String)context.get("account");
/*    */     
/* 34 */     logger.debug("montoPago: " + montoPago);
/*    */     
/* 36 */     if (ticket != null && ticket.getInfoTransaction() != null) {
/* 37 */       boolean isRefundValid = false;
/*    */ 
/*    */       
/* 40 */       InfoTransaction infoTransaction = ticket.getInfoTransaction();
/* 41 */       List transactions = infoTransaction.getTransaction();
/* 42 */       Iterator iterator = transactions.iterator();
/*    */       
/* 44 */       while (iterator.hasNext()) {
/*    */         
/* 46 */         TransactionDevProsa transactionDevProsa = iterator.next();
/*    */         
/* 48 */         if (transactionDevProsa.getTarjeta().equalsIgnoreCase(tarjeta) && !transactionDevProsa.isReturned()) {
/* 49 */           logger.debug("Se encontro la tarjeta...");
/* 50 */           isTarjetaEncontrada = true;
/*    */           
/* 52 */           DecimalNumber montoDevProsa = new DecimalNumber(transactionDevProsa.getMonto());
/*    */ 
/*    */           
/* 55 */           if (montoPago.lessOrEqual(montoDevProsa)) {
/* 56 */             logger.debug("El monto es menor o igual, proede con la devolucion");
/* 57 */             isRefundValid = true;
/* 58 */             context.put("getInfoTransaction", transactionDevProsa);
/*    */             
/*    */             break;
/*    */           } 
/*    */         } 
/*    */       } 
/* 64 */       if (!isRefundValid) {
/*    */         
/* 66 */         if (!isTarjetaEncontrada) {
/* 67 */           logger.debug("Tarjeta no encontrada...");
/* 68 */           throw BcBusinessExceptionFactory.create(11478);
/*    */         } 
/* 70 */         logger.debug("El monto no es valido...");
/* 71 */         throw BcBusinessExceptionFactory.create(11477);
/*    */       } 
/*    */     } 
/*    */ 
/*    */ 
/*    */ 
/*    */     
/* 78 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateReturnProsaInfoTransactionRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */