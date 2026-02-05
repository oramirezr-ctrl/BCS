/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.i18n.Messages;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.representations.WarningData;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.Warning;
/*    */ import java.util.ArrayList;
/*    */ import java.util.List;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ProcessBlackHawkMessageRule
/*    */   extends ProcessMessageAbstractRule
/*    */ {
/*    */   static Class array$B;
/*    */   
/*    */   protected String doIt(Context context) {
/* 25 */     (new ContextAssertions(context)).optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B)
/* 26 */       .mandatory("transaction", TicketLiverpool.class);
/*    */     
/* 28 */     if (context.get("vtolStoreResponse") == null) {
/* 29 */       logger.debug("ProcessBlackHawkMessageRule-VTOL_STORE_RESPONSE null");
/* 30 */       return null;
/*    */     } 
/*    */ 
/*    */     
/* 34 */     StoreLiverpoolOptions _storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/* 35 */     ItemTicketLiverpool _itemPrepaidcard = (ItemTicketLiverpool)context.get("prepaidCardItem");
/*    */ 
/*    */     
/* 38 */     byte[] _response = (byte[])context.get("vtolStoreResponse");
/*    */ 
/*    */     
/* 41 */     int _responseCode = getResponseCode(_response);
/*    */ 
/*    */     
/* 44 */     String _responseMessage = getResponseValue(_response);
/*    */     
/* 46 */     if (_responseCode == 1) {
/* 47 */       String _authotizationCode = _responseMessage.substring(3, 11);
/* 48 */       if (StringUtils.startsWithIgnoreCase(_authotizationCode.toUpperCase(), "B")) {
/* 49 */         _itemPrepaidcard.setPrepaidCardResponseMessage(Messages.get("message.offline.prepaidCard"));
/* 50 */         _itemPrepaidcard.setPrepaidCardOfLine(true);
/*    */       } 
/* 52 */       _itemPrepaidcard.setBhAuthorizationCode(_authotizationCode);
/* 53 */       _itemPrepaidcard.setPrepaidCardResponseCode(StringUtils.leftPad(_responseCode + "", 2, "0"));
/* 54 */     } else if (!((ItemLiverpool)_itemPrepaidcard.getItem()).getGroup().equals(_storeOptions.getBiaaniItemGroup()) && _responseCode != 2) {
/* 55 */       _itemPrepaidcard.setPrepaidCardResponseMessage(Messages.get("message.offline.prepaidCard"));
/* 56 */       _itemPrepaidcard.setBhAuthorizationCode("00000000");
/* 57 */       _itemPrepaidcard.setPrepaidCardOfLine(true);
/* 58 */     } else if (_responseCode == 2) {
/*    */       
/* 60 */       _itemPrepaidcard.setPrepaidCardOfFail(true);
/* 61 */       _itemPrepaidcard.setRegistrado(false);
/*    */       
/* 63 */       List warningList = new ArrayList();
/* 64 */       Warning wd = new Warning();
/* 65 */       wd.setMessage(Messages.get("error.INVALID_PREPAID_NO_AUTHORIZED"));
/* 66 */       warningList.add(wd);
/* 67 */       context.put("warningList", warningList);
/*    */       
/* 69 */       context.put("prepaidNoAutorized", Boolean.TRUE);
/*    */     }
/* 71 */     else if (((ItemLiverpool)_itemPrepaidcard.getItem()).getGroup().equals(_storeOptions.getBiaaniItemGroup()) && _responseCode == 9) {
/*    */       
/* 73 */       _itemPrepaidcard.setPrepaidCardOfFail(true);
/* 74 */       _itemPrepaidcard.setRegistrado(false);
/*    */       
/* 76 */       List warningList = new ArrayList();
/* 77 */       Warning wd = new Warning();
/* 78 */       wd.setMessage(Messages.get("error.INVALID_PREPAID_NO_AUTHORIZED"));
/* 79 */       warningList.add(wd);
/* 80 */       context.put("warningList", warningList);
/*    */       
/* 82 */       context.put("prepaidBiaaniNoCics", Boolean.TRUE);
/*    */     } else {
/* 84 */       _itemPrepaidcard.setPrepaidCardOfFail(true);
/*    */       
/* 86 */       _itemPrepaidcard.setRegistrado(false);
/* 87 */       List warningList = new ArrayList();
/* 88 */       WarningData wd = new WarningData();
/* 89 */       wd.setLarge(Boolean.FALSE);
/* 90 */       wd.setTitle("");
/* 91 */       wd.setMessage(_responseMessage + ": " + _itemPrepaidcard.getItem().getDescription());
/* 92 */       warningList.add(wd);
/* 93 */       context.put("warningList", warningList);
/*    */     } 
/*    */     
/* 96 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessBlackHawkMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */