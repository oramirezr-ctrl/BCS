/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.promo;
/*    */ 
/*    */ import ar.com.retailsolutions.promo.client.IContext;
/*    */ import ar.com.retailsolutions.promo.client.IRequestLine;
/*    */ import ar.com.retailsolutions.promo.client.util.PromoClientException;
/*    */ import com.synthesis.bridge.bcore.business.rules.promo.AddCustomerPromoRule;
/*    */ import com.synthesis.bridge.bcore.entities.TerminalOptions;
/*    */ import com.synthesis.bridge.bcore.entities.party.customer.Customer;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.Employee;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class AddCustomerPromoLiverpoolRule
/*    */   extends AddCustomerPromoRule
/*    */ {
/*    */   protected IRequestLine AddCustomer(IContext promoContext, TerminalOptions to, Customer customer) throws PromoClientException {
/* 17 */     IRequestLine line = promoContext.getNewLine("customer");
/*    */     
/* 19 */     Employee employee = (Employee)customer;
/* 20 */     if (to.getPromoCustomerType().booleanValue() && employee.getType() != null) {
/* 21 */       Boolean isKiosco = (Boolean)employee.getProperties().get("isKiosco");
/* 22 */       String typeCustomer = employee.getType().trim();
/* 23 */       if (Boolean.TRUE.equals(isKiosco)) {
/* 24 */         typeCustomer = "empleadosP";
/*    */       }
/*    */       
/* 27 */       line.addAttribute("type", typeCustomer);
/*    */     } 
/*    */     
/* 30 */     if (to.getPromoCustomerId().booleanValue() && employee.getAccount() != null) {
/* 31 */       line.addAttribute("id", employee.getAccount().toString());
/*    */     }
/* 33 */     return line;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\promo\AddCustomerPromoLiverpoolRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */