/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.transactions.builder;
/*    */ 
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.transactions.Request;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class RequestBuilder
/*    */ {
/* 10 */   private Request request = new Request();
/*    */ 
/*    */   
/*    */   public RequestBuilder request(String request) {
/* 14 */     this.request.setRequest(request);
/* 15 */     return this;
/*    */   }
/*    */   
/*    */   public RequestBuilder waitingMessage(String waitingMessage) {
/* 19 */     this.request.setWaitingMessage(waitingMessage);
/* 20 */     return this;
/*    */   }
/*    */   
/*    */   public RequestBuilder errorCode(int errorCode) {
/* 24 */     this.request.setErrorCode(errorCode);
/* 25 */     return this;
/*    */   }
/*    */   
/*    */   public RequestBuilder embeddedMockTag(String embeddedMockTag) {
/* 29 */     this.request.setEmbeddedMockTag(embeddedMockTag);
/* 30 */     return this;
/*    */   }
/*    */   
/*    */   public Request build() {
/* 34 */     return this.request;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\transactions\builder\RequestBuilder.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */