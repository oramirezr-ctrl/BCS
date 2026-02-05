/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.DeptCreditCardAllowed;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import java.util.Iterator;
/*    */ import java.util.List;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidateTokapayRestrictionItemsRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 24 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/* 25 */       .mandatory("storeOptions", StoreLiverpoolOptions.class);
/*    */     
/* 27 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/* 28 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/* 29 */     List restrictedDptosList = storeOptions.getDeptsCreditCardAllowed();
/*    */     
/* 31 */     if (restrictedDptosList != null && !restrictedDptosList.isEmpty()) {
/* 32 */       List items = ticket.getNotAnnulledItems();
/* 33 */       for (int i = 0; i < items.size(); i++) {
/* 34 */         ItemTicketLiverpool itemTicket = items.get(i);
/* 35 */         if (itemTicket != null && itemTicket.getItem() != null) {
/* 36 */           ItemLiverpool item = (ItemLiverpool)itemTicket.getItem();
/* 37 */           if (item != null) {
/* 38 */             String itemGroup = item.getGroup();
/* 39 */             String itemDept = item.getHierarchyGroup().getCode();
/*    */             
/* 41 */             if (itemGroup != null && itemDept != null) {
/* 42 */               Iterator it = restrictedDptosList.iterator();
/* 43 */               while (it.hasNext()) {
/* 44 */                 DeptCreditCardAllowed deptRestriction = it.next();
/*    */                 
/* 46 */                 boolean deptMatches = false;
/* 47 */                 boolean groupMatches = false;
/*    */                 
/* 49 */                 if (deptRestriction != null) {
/* 50 */                   if (deptRestriction.getSection() != null) {
/* 51 */                     deptMatches = itemDept.trim().equals(deptRestriction.getSection().trim());
/*    */                   }
/* 53 */                   if (deptRestriction.getGroup() != null) {
/* 54 */                     groupMatches = itemGroup.trim().equals(deptRestriction.getGroup().trim());
/*    */                   }
/* 56 */                   if (deptMatches && groupMatches) {
/* 57 */                     throw BcBusinessExceptionFactory.create(11812);
/*    */                   }
/*    */                 } 
/*    */               } 
/*    */             } 
/*    */           } 
/*    */         } 
/*    */       } 
/*    */     } 
/* 66 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ValidateTokapayRestrictionItemsRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */