/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.Warning;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.ArrayUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ValidateDownloadableItemRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*     */   protected String doIt(Context context) {
/*  35 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  36 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */     
/*  38 */     List itemsVoid = (ArrayList)context.get("itemsToVoid");
/*     */     
/*  40 */     if (itemsVoid != null && itemsVoid.size() > 0 && ticket.isFlagDownloadableItem()) {
/*  41 */       ticket.setFlagDownloadableItem(false);
/*  42 */       return null;
/*     */     } 
/*     */     
/*  45 */     Boolean isTotalizeTransaction = context.getBoolean("isTotalizeTransaction", Boolean.FALSE);
/*  46 */     if (Boolean.TRUE.equals(isTotalizeTransaction) && ticket != null && ticket.isFlagDownloadableItem() && context.get("promoOptionSelected") == null) {
/*     */       try {
/*  48 */         (new ContextAssertions(context)).mandatory("emailForDownloadableItem", String.class);
/*  49 */       } catch (Exception e) {
/*  50 */         OperatorSession session = (OperatorSession)context.get("session");
/*  51 */         FieldLiverpoolRequest _fieldRequest = new FieldLiverpoolRequest("emailForDownloadableItem", "alphanumeric");
/*     */         
/*  53 */         _fieldRequest.putAdditionalInformation("labelTitle", 
/*  54 */             Messages.get("label.required.labelEmailForDownloadableItemTitle"));
/*     */         
/*  56 */         session.addFieldRequest((FieldRequest)_fieldRequest);
/*  57 */         throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */       } 
/*     */       
/*  60 */       String email = context.getString("emailForDownloadableItem");
/*  61 */       if (!Util.validateMailIncluyente(email)) {
/*  62 */         throw BcBusinessExceptionFactory.create(11177);
/*     */       }
/*  64 */       ticket.setEmailForDownloadableItem(email);
/*  65 */       context.put("isTotalizeTransaction", Boolean.FALSE);
/*     */ 
/*     */       
/*  68 */       List warningListFinish = new ArrayList();
/*  69 */       if (context.get("warningList") != null) {
/*  70 */         warningListFinish = (List)context.get("warningList");
/*     */       }
/*  72 */       Warning warningFinish = new Warning();
/*  73 */       warningFinish.setMessage(Messages.get("warning.sale.downloable.item.message"));
/*  74 */       warningListFinish.add(warningFinish);
/*  75 */       context.put("warningList", warningListFinish);
/*     */     } 
/*     */     
/*  78 */     if (ticket != null && (ticket.getType().is(TransactionSubtype.SALE) || ticket.getType().is(TransactionSubtype.RETURN)) && context
/*  79 */       .get("item") != null && storeOptions.getDownloadableItemsGroup() != null) {
/*  80 */       ItemLiverpool itemLiverpool = (ItemLiverpool)context.get("item");
/*     */       
/*  82 */       boolean isDownloadableItem = (itemLiverpool.getGroup() != null && ArrayUtils.contains((Object[])storeOptions.getDownloadableItemsGroup().split(","), itemLiverpool
/*  83 */           .getGroup().replaceFirst("^0*", "")));
/*     */       
/*  85 */       if (ticket.getType().is(TransactionSubtype.SALE)) {
/*     */         
/*  87 */         if (isDownloadableItem && ticket.getItemsWithoutAnnulled().size() > 0) {
/*  88 */           if (ticket.isFlagDownloadableItem()) {
/*  89 */             throw BcBusinessExceptionFactory.create(11500);
/*     */           }
/*  91 */           throw BcBusinessExceptionFactory.create(11498);
/*     */         } 
/*     */ 
/*     */ 
/*     */         
/*  96 */         if (!isDownloadableItem && ticket.isFlagDownloadableItem()) {
/*  97 */           throw BcBusinessExceptionFactory.create(11498);
/*     */         }
/*     */ 
/*     */         
/* 101 */         DecimalNumber itemQty = (DecimalNumber)context.get("itemQty");
/* 102 */         if (itemQty != null && itemQty.intValue() > 1 && isDownloadableItem)
/* 103 */           throw BcBusinessExceptionFactory.create(11499); 
/* 104 */       } else if (isDownloadableItem && ticket.getType().is(TransactionSubtype.RETURN)) {
/* 105 */         throw BcBusinessExceptionFactory.create(11502);
/*     */       } 
/* 107 */       ticket.setFlagDownloadableItem(isDownloadableItem);
/*     */     } 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 113 */     return null;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateDownloadableItemRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */