/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.monedero;
/*    */ 
/*    */ import ar.com.retailsolutions.promo.client.IAttribute;
/*    */ 
/*    */ public class Attribute
/*    */   implements IAttribute {
/*    */   public Attribute(String attribute, String value) {
/*  8 */     this.attribute = attribute;
/*  9 */     this.value = value;
/*    */   }
/*    */   private String attribute;
/*    */   private String value;
/*    */   
/*    */   public String getName() {
/* 15 */     return null;
/*    */   }
/*    */   
/*    */   public String getValue() {
/* 19 */     return this.value;
/*    */   }
/*    */   
/*    */   public void setValue(String value) {
/* 23 */     this.value = value;
/*    */   }
/*    */   
/*    */   public String getAttribute() {
/* 27 */     return this.attribute;
/*    */   }
/*    */   
/*    */   public void setAttribute(String attribute) {
/* 31 */     this.attribute = attribute;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\monedero\Attribute.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */