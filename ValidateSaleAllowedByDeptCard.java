/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments.card;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.transactions.ItemTicket;
/*    */ import com.synthesis.bridge.bcore.entities.transactions.Ticket;
/*    */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*    */ import com.synthesis.bridge.bcore.operations.base.Rule;
/*    */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.exception.BcAdditionalDataChoiceException;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ import java.util.Iterator;
/*    */ import java.util.List;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidateSaleAllowedByDeptCard
/*    */   extends BusinessAbstractRule
/*    */   implements Rule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 29 */     Ticket ticket = (Ticket)context.get("transaction");
/*    */     
/* 31 */     if (!ticket.getType().is(TransactionSubtype.SALE) || !Util.isBinSaleByDept(context)) {
/* 32 */       return null;
/*    */     }
/*    */     
/* 35 */     List items = ticket.getItems();
/* 36 */     Iterator it = items.iterator();
/* 37 */     DecimalNumber sumItems = DecimalNumber.ZERO;
/* 38 */     DecimalNumber sumItemsRestricted = DecimalNumber.ZERO;
/* 39 */     DecimalNumber totalAllowed = DecimalNumber.ZERO;
/*    */     
/* 41 */     while (it.hasNext()) {
/* 42 */       ItemTicket itemTicket = it.next();
/* 43 */       ItemLiverpool item = (ItemLiverpool)itemTicket.getItem();
/* 44 */       DecimalNumber price = itemTicket.getExtendedPrice().sub(itemTicket.getDiscountPromoTotal().abs());
/* 45 */       String group = item.getGroup();
/* 46 */       String dept = item.getHierarchyGroup().getCode();
/* 47 */       StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*    */       
/* 49 */       if (Util.isBinRestrictedByDeptCard(dept, group, storeOptions)) {
/* 50 */         if (!itemTicket.isVoidFlag()) {
/* 51 */           sumItemsRestricted = sumItemsRestricted.add(price); continue;
/*    */         } 
/* 53 */         sumItemsRestricted = sumItemsRestricted.sub(price);
/*    */         continue;
/*    */       } 
/* 56 */       if (!itemTicket.isVoidFlag()) {
/* 57 */         sumItems = sumItems.add(price); continue;
/*    */       } 
/* 59 */       sumItems = sumItems.sub(price);
/*    */     } 
/*    */ 
/*    */ 
/*    */ 
/*    */     
/* 65 */     if (sumItemsRestricted.greaterOrEqual(DecimalNumber.ZERO) && sumItems.lessOrEqual(DecimalNumber.ZERO)) {
/* 66 */       throw BcBusinessExceptionFactory.create(11455);
/*    */     }
/* 68 */     totalAllowed = ticket.getTotalBalance().sub(sumItemsRestricted);
/* 69 */     if (totalAllowed.lessOrEqual(DecimalNumber.ZERO)) {
/* 70 */       throw BcBusinessExceptionFactory.create(11456);
/*    */     }
/*    */     
/* 73 */     if (totalAllowed.greater(DecimalNumber.ZERO) && sumItemsRestricted.greater(DecimalNumber.ZERO)) {
/*    */       try {
/* 75 */         (new ContextAssertions(context)).mandatory("cardPaymentByDeptsAccepted", Boolean.class);
/* 76 */       } catch (Exception e) {
/* 77 */         FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("cardPaymentByDeptsAccepted", "boolean");
/*    */ 
/*    */         
/* 80 */         throw new BcAdditionalDataChoiceException(fieldRequest, ConstantsLiverpool.ChoiceType.CHOICE_BUTTON);
/*    */       } 
/* 82 */       Boolean cardPaymentByDeptsAccepted = (Boolean)context.get("cardPaymentByDeptsAccepted");
/* 83 */       if (!cardPaymentByDeptsAccepted.booleanValue()) {
/* 84 */         throw BcBusinessExceptionFactory.create(11170);
/*    */       }
/* 86 */       context.put("paymentAmount", totalAllowed);
/*    */     } 
/* 88 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\card\ValidateSaleAllowedByDeptCard.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */