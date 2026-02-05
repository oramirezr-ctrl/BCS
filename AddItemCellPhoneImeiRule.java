/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.items;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.entities.IItem;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.bcore.operations.base.AbstractRule;
/*     */ import com.synthesis.bridge.bcore.operations.base.Rule;
/*     */ import com.synthesis.bridge.bcore.operations.exceptions.BcBusinessException;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.exception.BcAdditionalDataListRequiredException;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.StringUtilsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ public class AddItemCellPhoneImeiRule
/*     */   extends AbstractRule
/*     */   implements Rule
/*     */ {
/*  38 */   private static final Logger logger = Logger.getLogger(ValidateSalesExtemporaneaRule.class);
/*     */   
/*     */   protected String doIt(Context context) {
/*  41 */     (new ContextAssertions(context)).mandatory("item", ItemLiverpool.class);
/*  42 */     OperatorSession session = (OperatorSession)context.get("session");
/*  43 */     ItemLiverpool itemLiverpool = (ItemLiverpool)context.get("item");
/*  44 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */     
/*  46 */     boolean isCellPhone = validateItem(storeOptions, itemLiverpool);
/*  47 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/*  48 */     if (ticketLiverpool.is(TransactionSubtypeLiverpool.REFUND_NORMAL)) {
/*  49 */       return null;
/*     */     }
/*  51 */     if (ticketLiverpool.isRequiredSim() && ticketLiverpool.getItemQTYCare() != null && ticketLiverpool
/*  52 */       .getItemQTYCare().intValue() == 1) {
/*  53 */       context.put("salesRequestApproved", Boolean.TRUE);
/*  54 */       if (ticketLiverpool.getTypeCare() != null) {
/*  55 */         context.put("careType", ticketLiverpool.getTypeCare());
/*     */       }
/*  57 */       if (ticketLiverpool.isRequiredSim()) {
/*  58 */         context.put("requiredSim", Boolean.TRUE);
/*     */       }
/*     */     } 
/*  61 */     if ((ticketLiverpool.is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_XTEND) || ticketLiverpool
/*  62 */       .is(TransactionSubtypeLiverpool.DEVO_LIVERPOOL_XTEND)) && itemLiverpool
/*  63 */       .isLiverpoolXtendBy(storeOptions)) {
/*  64 */       setImeiXtend(context);
/*     */     }
/*     */     
/*  67 */     if (ticketLiverpool.is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_TRADE_IN)) {
/*  68 */       String imeiConfirmTradein = (String)context.get("imeiConfirmationTradeIn");
/*  69 */       if (StringUtils.isNotEmpty(imeiConfirmTradein)) {
/*  70 */         context.put("imeiConfirm", imeiConfirmTradein);
/*     */       }
/*  72 */       if (isCellPhone) {
/*  73 */         itemLiverpool.setCellPhone(isCellPhone);
/*     */       }
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/*  79 */     if ((Util.isProductApple(context) || 
/*  80 */       Util.isProductSamsung(context)) && context
/*     */       
/*  82 */       .get("appleCareSerialNumber") != null && context
/*     */       
/*  84 */       .get("listCare") != null && context
/*     */       
/*  86 */       .get("planAppleItemSeq") == null && context
/*  87 */       .get("aceptedPlanApple") == null && 
/*     */       
/*  89 */       !context.getBool("errorgetInformationSalesCare")) {
/*  90 */       return null;
/*     */     }
/*     */     
/*  93 */     if (isCellPhone && !itemLiverpool.isCare()) {
/*     */       
/*  95 */       if (ticketLiverpool.getAdditionalSubType().is(TransactionSubtypeLiverpool.REFUND_MARKETPLACE_TRANSACTION) || ticketLiverpool
/*  96 */         .getAdditionalSubType().is(TransactionSubtypeLiverpool.REFUND_GIFTS_PLAN) || ticketLiverpool
/*  97 */         .getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MARKETPLACE)) {
/*  98 */         return null;
/*     */       }
/*     */ 
/*     */       
/* 102 */       DecimalNumber itemQty = (DecimalNumber)context.get("itemQty");
/* 103 */       if (itemQty != null && itemQty.greater(DecimalNumber.ONE)) {
/* 104 */         throw BcBusinessExceptionFactory.create(11584);
/*     */       }
/* 106 */       if (context.get("planAppleItemSeq") == null) {
/* 107 */         itemLiverpool.setCellPhone(isCellPhone);
/* 108 */         itemLiverpool.setRequireActivateSim(Util.requireActivateSim(storeOptions, itemLiverpool));
/*     */       } 
/*     */       
/* 111 */       if (validateIsNoPos(context) && (ticketLiverpool
/* 112 */         .getInsuranceAccepted() == null || (ticketLiverpool
/* 113 */         .getInsuranceAccepted() != null && ticketLiverpool
/* 114 */         .getInsuranceAccepted().booleanValue())) && ticketLiverpool
/* 115 */         .getSkuInRelationToInsurance() != null && ticketLiverpool
/* 116 */         .getCellSkuInRelationToInsurance() != null && 
/* 117 */         !ticketLiverpool.getCellSkuInRelationToInsurance().booleanValue() && ticketLiverpool
/* 118 */         .getPolizaSeguro() == null) {
/* 119 */         return null;
/*     */       }
/* 121 */       if (Util.isProductSamsung(context) && 
/* 122 */         Util.containsAppleSchematic(context, itemLiverpool.getEsquemaCare()) && (ticketLiverpool
/* 123 */         .getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_NORMAL) || ticketLiverpool
/* 124 */         .getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_TRADE_IN)) && ticketLiverpool
/* 125 */         .getNumberSerialCare() != null && ticketLiverpool
/* 126 */         .getNumberSerialCare().length() == 15) {
/* 127 */         String imei = ticketLiverpool.getNumberSerialCare();
/* 128 */         context.put("imei", imei);
/* 129 */         context.put("imeiConfirm", imei);
/*     */       } 
/*     */ 
/*     */       
/* 133 */       validateImei(context, ticketLiverpool, itemLiverpool);
/*     */     } else {
/*     */       
/* 136 */       itemLiverpool.setRequireActivateSim(Boolean.FALSE.booleanValue());
/*     */     } 
/*     */     
/* 139 */     boolean reloadView = context.getBool("reloadViewCrossSelling");
/* 140 */     logger.debug("ReloadView: " + reloadView);
/* 141 */     if (context.get("segurosList") != null) {
/* 142 */       logger.debug("Venta cruzada seguros");
/* 143 */     } else if (context.get("warratiesList") != null) {
/* 144 */       logger.debug("Venta cruzada garantias");
/*     */     } 
/* 146 */     if (ticketLiverpool.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_NORMAL) && context
/* 147 */       .getBool("reloadViewCrossSelling") && context
/* 148 */       .get("segurosItemSeq") == null && 
/* 149 */       context.get("session") != null && (context.get("segurosList") != null || context.get("warratiesList") != null)) {
/* 150 */       logger.debug("Mostrar pantalla de seguros");
/*     */       
/* 152 */       session.addFieldRequest(new FieldRequest("warrantedItemSeq", "integer"));
/*     */       
/* 154 */       throw new BcAdditionalDataListRequiredException(context, "warrantyList");
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 159 */     ticketLiverpool.setRequiredSim(false);
/* 160 */     ticketLiverpool.setItemQTYCare(null);
/* 161 */     ticketLiverpool.setTypeCare(null);
/* 162 */     context.put("item", itemLiverpool);
/*     */ 
/*     */     
/* 165 */     return null;
/*     */   }
/*     */   
/*     */   private void validateImei(Context context, TicketLiverpool ticketLiverpool, ItemLiverpool itemLiverpool) {
/* 169 */     String imei = context.getString("imei");
/* 170 */     if (context.get("entryMethod") != null) {
/* 171 */       EntryMethodData entryMethodData = (EntryMethodData)context.get("entryMethod");
/* 172 */       if (entryMethodData != null && entryMethodData.is(EntryMethodData.SCNR) && !StringUtils.isEmpty(imei)) {
/* 173 */         context.put("imeiConfirm", imei);
/*     */       }
/*     */     } 
/* 176 */     String imeiConfirm = context.getString("imeiConfirm");
/* 177 */     String numberSerialCare = ticketLiverpool.getNumberSerialCare();
/*     */     
/* 179 */     boolean noValidaLongitud = false;
/*     */     
/* 181 */     if (imei == null && numberSerialCare != null && ticketLiverpool
/* 182 */       .is(TransactionSubtypeLiverpool.VENTA_EXTEMPORANEA)) {
/* 183 */       context.put("imei", numberSerialCare);
/* 184 */       imei = numberSerialCare;
/* 185 */       imeiConfirm = numberSerialCare;
/* 186 */       noValidaLongitud = true;
/*     */     } 
/*     */     
/* 189 */     if (Util.isProductApple(context) && !ticketLiverpool.is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_XTEND)) {
/*     */       return;
/*     */     }
/* 192 */     if (StringUtils.isEmpty(imei)) {
/* 193 */       context.put("item", itemLiverpool);
/*     */       
/* 195 */       OperatorSession session = (OperatorSession)context.get("session");
/* 196 */       List activeDevice = new ArrayList();
/* 197 */       FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("imei", "alphanumeric", "imei", "titleImei");
/*     */ 
/*     */ 
/*     */       
/* 201 */       activeDevice.add(EntryMethodData.SCNR.toString());
/* 202 */       fieldRequest.putAdditionalInformation("activeDevice", activeDevice);
/* 203 */       session.addFieldRequest((FieldRequest)fieldRequest);
/* 204 */       throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */     } 
/* 206 */     isValidateImei(imei, imeiConfirm, noValidaLongitud);
/*     */     
/* 208 */     if (StringUtils.isEmpty(imeiConfirm)) {
/* 209 */       OperatorSession session = (OperatorSession)context.get("session");
/* 210 */       List activeDevice = new ArrayList();
/* 211 */       FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("labelTitleImeiXtend", "alphanumeric", "imeiConfirm", "titleImei");
/*     */ 
/*     */ 
/*     */       
/* 215 */       activeDevice.add(EntryMethodData.SCNR.toString());
/* 216 */       fieldRequest.putAdditionalInformation("activeDevice", activeDevice);
/* 217 */       session.addFieldRequest((FieldRequest)fieldRequest);
/* 218 */       throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */     } 
/* 220 */     isValidateImei(imei, imeiConfirm, noValidaLongitud);
/*     */     
/* 222 */     if (validateUniqueIMEI(context)) {
/* 223 */       throw new BcBusinessException(Messages.get("label.imei.not.unique.transaction"), 11582, new Object[] { imei });
/*     */     }
/*     */     
/* 226 */     logger.debug("IMEI SCANEADO - " + imei);
/* 227 */     List items = ticketLiverpool.getItems();
/* 228 */     if ((Util.isProductApple(context) || 
/* 229 */       Util.isProductSamsung(context)) && items != null && items
/*     */       
/* 231 */       .size() != 0) {
/* 232 */       setImei(context);
/*     */     } else {
/* 234 */       itemLiverpool.setImei(imei.replaceAll(" ", ""));
/*     */     } 
/*     */   }
/*     */   private void isValidateImei(String imei, String confirmImei, boolean noValidaLongitud) {
/* 238 */     if (StringUtils.isNotEmpty(imei) && imei.length() != 15 && !noValidaLongitud)
/*     */     {
/* 240 */       throw new BcBusinessException(Messages.get("label.imei.invalid.length"), 11568);
/*     */     }
/*     */     
/* 243 */     if (StringUtils.isNotEmpty(confirmImei) && confirmImei.length() != 15 && noValidaLongitud)
/*     */     {
/* 245 */       throw new BcBusinessException(Messages.get("label.imei.invalid.length"), 11568);
/*     */     }
/*     */     
/* 248 */     if (StringUtils.isNotEmpty(imei) && StringUtils.isNotEmpty(confirmImei) && !confirmImei.equals(imei)) {
/* 249 */       throw BcBusinessExceptionFactory.create(11757);
/*     */     }
/*     */   }
/*     */   
/*     */   private boolean validateItem(StoreLiverpoolOptions storeOptions, ItemLiverpool itemLiverpool) {
/* 254 */     String groupsStr = (storeOptions.getGroupActivationSIM() != null) ? storeOptions.getGroupActivationSIM() : "";
/*     */     
/* 256 */     boolean isCellPhone = false;
/*     */     
/* 258 */     if (!StringUtils.isEmpty(groupsStr)) {
/* 259 */       String[] groups = groupsStr.split(",");
/* 260 */       String itemGroupStr = (itemLiverpool.getGroup() != null) ? itemLiverpool.getGroup().replaceAll(" ", "") : "";
/* 261 */       itemGroupStr = StringUtilsLiverpool.removeLeadingZeros(itemGroupStr);
/* 262 */       isCellPhone = Util.findIntValueInArray(groups, itemGroupStr);
/*     */     } 
/*     */     
/* 265 */     return isCellPhone;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean validateUniqueIMEI(Context context) {
/* 271 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/* 272 */     boolean validate = false;
/* 273 */     List itemsWithoutAnnulled = ticketLiverpool.getItemsWithoutAnnulled();
/* 274 */     if (itemsWithoutAnnulled != null && itemsWithoutAnnulled.size() > 0) {
/* 275 */       ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/* 276 */       String imei = context.getString("imei");
/* 277 */       Iterator it = itemsWithoutAnnulled.iterator();
/* 278 */       while (it.hasNext()) {
/* 279 */         ItemTicketLiverpool itemTicketLiverpool = it.next();
/* 280 */         ItemLiverpool item = (ItemLiverpool)itemTicketLiverpool.getItem();
/* 281 */         if (item.isCellPhone() && item.isRequireActivateSim() && item.getPrice().greater(DecimalNumber.ZERO) && 
/* 282 */           !validateSameItemCodeNoPos(item, context, terminalDao) && item
/* 283 */           .getImei() != null && item.getImei().equals(imei.replaceAll(" ", ""))) {
/* 284 */           validate = true;
/*     */           
/*     */           break;
/*     */         } 
/*     */       } 
/*     */     } 
/* 290 */     return validate;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private boolean validateIsNoPos(Context context) {
/* 299 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*     */     
/* 301 */     if (Util.isMobileTerminal(context, terminalDao) || Util.isWebTerminal(context, terminalDao)) {
/* 302 */       return true;
/*     */     }
/* 304 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private boolean validateSameItemCodeNoPos(ItemLiverpool item, Context context, ITerminalDAO terminalDao) {
/* 317 */     if (validateIsNoPos(context) && item
/* 318 */       .getInternalCode().equals(context.get("itemCode"))) {
/* 319 */       return true;
/*     */     }
/* 321 */     return false;
/*     */   }
/*     */   
/*     */   protected void setImei(Context context) {
/* 325 */     if (context.get("transaction") instanceof TicketLiverpool) {
/* 326 */       TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/* 327 */       List items = ticketLiverpool.getItems();
/*     */       
/* 329 */       String imei = context.getString("imei");
/* 330 */       if (items != null && items.size() != 0) {
/* 331 */         for (int i = items.size() - 1; i >= 0; i--) {
/* 332 */           ItemTicketLiverpool itemTicketLiverpool = items.get(i);
/* 333 */           if (!itemTicketLiverpool.isVoiding() && !itemTicketLiverpool.isVoidFlag()) {
/*     */ 
/*     */             
/* 336 */             ItemLiverpool item = (ItemLiverpool)itemTicketLiverpool.getItem();
/* 337 */             if (item.isCellPhone() && item.getImei() == null) {
/* 338 */               item.setImei(imei);
/* 339 */               itemTicketLiverpool.setItem((IItem)item);
/* 340 */               ticketLiverpool.setItems(items);
/*     */               break;
/*     */             } 
/*     */           } 
/*     */         } 
/*     */       }
/*     */     } 
/*     */   }
/*     */   
/*     */   protected void setImeiXtend(Context context) {
/* 350 */     if (context.get("transaction") instanceof TicketLiverpool) {
/* 351 */       TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/* 352 */       List items = ticketLiverpool.getItems();
/* 353 */       String imei = ticketLiverpool.getLvpXtendData().getImei();
/* 354 */       if (imei != null && imei.length() > 0) {
/* 355 */         context.put("imei", imei);
/* 356 */         context.put("imeiConfirm", imei);
/*     */       } 
/*     */       
/* 359 */       if (items != null && items.size() != 0) {
/* 360 */         ItemTicketLiverpool itemTicketLiverpool = items.get(0);
/* 361 */         ItemLiverpool item = (ItemLiverpool)itemTicketLiverpool.getItem();
/* 362 */         item.setImei(imei);
/* 363 */         if (ticketLiverpool.getNumberSerialCare() != null && 
/* 364 */           !StringUtils.isEmpty(ticketLiverpool.getNumberSerialCare())) {
/* 365 */           itemTicketLiverpool.setSerialNumber(ticketLiverpool.getNumberSerialCare());
/*     */         }
/* 367 */         itemTicketLiverpool.setItem((IItem)item);
/* 368 */         ticketLiverpool.setItems(items);
/*     */       } 
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\items\AddItemCellPhoneImeiRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */