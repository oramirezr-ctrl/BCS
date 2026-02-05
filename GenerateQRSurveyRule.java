/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.printer;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.transactions.helper.GenerateQRHelper;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.QRConfiguration;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.QrSurveyConf;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.QrSurveyData;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.RestaurantData;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.QRSurveyTransactionTypes;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.QRTypes;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.QRCoDiUtil;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import com.synthesis.fwk.util.encode.Base64;
/*     */ import java.text.SimpleDateFormat;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ public class GenerateQRSurveyRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  34 */   private static Logger logger = Logger.getLogger(GenerateQRSurveyRule.class);
/*     */   
/*  36 */   public static final SimpleDateFormat FORMATTER_ddMMyyyy_DASHES = new SimpleDateFormat("yyyy-MM-dd");
/*     */   
/*     */   public static final String prfxGenerateUr = "encuesta.qr.";
/*     */   private String groupBx;
/*     */   
/*     */   protected String doIt(Context context) {
/*  42 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */     
/*  44 */     boolean generateQR = false;
/*  45 */     Transaction tx = (Transaction)context.get("transaction");
/*     */     
/*  47 */     if (storeOptions != null && storeOptions
/*  48 */       .getQrSurveyConf() != null && tx instanceof TicketLiverpool) {
/*     */       
/*  50 */       QrSurveyConf qrSurveyConf = storeOptions.getQrSurveyConf();
/*  51 */       TicketLiverpool ticketLiverpool = (TicketLiverpool)tx;
/*     */       
/*  53 */       String trxSubtypeCode = null;
/*  54 */       String group = null;
/*     */ 
/*     */       
/*  57 */       if ((new Boolean(qrSurveyConf.getQrSurvey())).booleanValue() && 
/*     */         
/*  59 */         !Boolean.valueOf(context.get("isWarrantyItem", Boolean.FALSE).toString()).booleanValue()) {
/*     */         
/*  61 */         logger.debug("Evaluating QR Survey...");
/*     */         
/*  63 */         DecimalNumber paymentsTotal = ticketLiverpool.getTotal();
/*  64 */         TransactionSubtype trxSubtype = ticketLiverpool.getAdditionalSubType();
/*     */         
/*  66 */         if (ticketLiverpool.getType().is(TransactionSubtype.SALE)) {
/*     */           
/*  68 */           if (trxSubtype.is(TransactionSubtypeLiverpool.SALE_RESTAURANTE) && paymentsTotal
/*  69 */             .greater(new DecimalNumber(qrSurveyConf.getRestaurantMinAmount())) && ticketLiverpool
/*  70 */             .getRestaurantData() != null && 
/*  71 */             isRestaurant(ticketLiverpool.getRestaurantData(), qrSurveyConf.getRestaurantSection(), qrSurveyConf.getRestaurantSku())) {
/*  72 */             generateQR = true;
/*  73 */             trxSubtypeCode = QRSurveyTransactionTypes.RESTAURANT.getCode();
/*  74 */             logger.debug("IS RESTAURANT");
/*  75 */           } else if (trxSubtype.is(TransactionSubtypeLiverpool.SALE_RESTAURANTE) && paymentsTotal
/*  76 */             .greater(new DecimalNumber(qrSurveyConf.getGourmetExpMinAmount())) && ticketLiverpool
/*  77 */             .getRestaurantData() != null && ticketLiverpool
/*  78 */             .getRestaurantData().isGourmet() && 
/*  79 */             isRestaurant(ticketLiverpool.getRestaurantData(), qrSurveyConf.getGourmetSection(), qrSurveyConf.getGourmetSku())) {
/*  80 */             generateQR = true;
/*  81 */             trxSubtypeCode = QRSurveyTransactionTypes.GOURMET_EXPERIENCE.getCode();
/*  82 */             logger.debug("IS RESTAURANT GOURMET");
/*  83 */           } else if (paymentsTotal.greater(new DecimalNumber(qrSurveyConf.getSaleMinAmount()))) {
/*  84 */             generateQR = true;
/*  85 */             trxSubtypeCode = QRSurveyTransactionTypes.SALE.getCode();
/*  86 */             logger.debug("IS SALE...");
/*  87 */           } else if (paymentsTotal.greaterOrEqual(new DecimalNumber(qrSurveyConf.getSaleBxMinAmount())) && 
/*  88 */             validateBx(ticketLiverpool.getNotAnnulledItems(), qrSurveyConf.getBxCveArt())) {
/*  89 */             generateQR = true;
/*  90 */             trxSubtypeCode = QRSurveyTransactionTypes.BX.getCode();
/*  91 */             logger.debug("IS SALE BX...");
/*  92 */             group = this.groupBx;
/*     */           } 
/*     */           
/*  95 */           if (group == null) {
/*  96 */             group = getGroupByItem(ticketLiverpool);
/*     */           }
/*     */         }
/*  99 */         else if ((trxSubtype.is(TransactionSubtypeLiverpool.PAYMENT_TOTAL_CARD) || trxSubtype
/* 100 */           .is(TransactionSubtypeLiverpool.PAYMENT_SEGMENT_CARD)) && paymentsTotal
/* 101 */           .abs().greater(new DecimalNumber(qrSurveyConf.getCreditMinAmount()))) {
/* 102 */           generateQR = true;
/* 103 */           trxSubtypeCode = QRSurveyTransactionTypes.CREDIT_PAYMENT.getCode();
/* 104 */           logger.debug("IS PAYMENT_ON_ACCOUNT");
/* 105 */         } else if (ticketLiverpool.getType().is(TransactionSubtype.RETURN) && paymentsTotal
/* 106 */           .abs().greater(new DecimalNumber(qrSurveyConf.getReturnMinAmount()))) {
/* 107 */           generateQR = true;
/* 108 */           trxSubtypeCode = QRSurveyTransactionTypes.REFUND.getCode();
/* 109 */           logger.debug("IS REFUND");
/* 110 */           group = getGroupByItem(ticketLiverpool);
/*     */         } 
/*     */       } 
/* 113 */       logger.debug("Generate QR: " + generateQR);
/*     */       
/* 115 */       if (generateQR) {
/*     */         
/* 117 */         QrSurveyData qrData = new QrSurveyData();
/* 118 */         qrData.setSellerId((String)context.get("userName"));
/* 119 */         qrData.setStoreCode((String)context.get("storeCode"));
/* 120 */         qrData.setTrxTypeCode(trxSubtypeCode);
/* 121 */         qrData.setBaseUrl(qrSurveyConf.getBaseUrl());
/* 122 */         qrData.setTicketId(StringUtils.leftPad(ticketLiverpool.getDocNumber(), 8, "0"));
/* 123 */         qrData.setArticleGroup(group);
/* 124 */         qrData.setTrxDate(FORMATTER_ddMMyyyy_DASHES.format(ticketLiverpool.getBeginDateTime()));
/*     */ 
/*     */         
/* 127 */         String url = generateUrl(qrData);
/* 128 */         logger.debug("QR URL: " + url);
/*     */ 
/*     */         
/* 131 */         QRConfiguration config = new QRConfiguration();
/* 132 */         config.setFileName(qrSurveyConf.getFileName());
/* 133 */         config.setHeight(qrSurveyConf.getHeight());
/* 134 */         config.setWidth(qrSurveyConf.getWidth());
/* 135 */         config.setPath(qrSurveyConf.getPath());
/* 136 */         config.setPathFx(qrSurveyConf.getPathFx());
/* 137 */         config.setUrl(url);
/* 138 */         config.setQrType(QRTypes.SURVEY.getCode());
/* 139 */         config.setLegend(Messages.get("label.required.legend"));
/*     */         
/* 141 */         ticketLiverpool.setQrConfiguration(config);
/* 142 */         ticketLiverpool.setSurveyLegend(Messages.get("label.required.qrsurvey.legend"));
/* 143 */         ticketLiverpool.setQrType(config.getQrType());
/*     */         
/* 145 */         if (Util.getJavaVersion() >= 7) {
/* 146 */           logger.debug("Obtenemos la imagen del QR");
/*     */           
/* 148 */           String imgQRcode = QRCoDiUtil.base64QRCoDi(url, 
/* 149 */               Integer.parseInt(qrSurveyConf.getHeight()), Integer.parseInt(qrSurveyConf.getWidth()));
/* 150 */           byte[] imgQRDecode = Base64.decode(imgQRcode);
/* 151 */           config.setImgQRDecode(imgQRDecode);
/*     */           
/* 153 */           GenerateQRHelper.saveQRFile(context, config);
/*     */         } else {
/* 155 */           context.put("confirmQrSurvey", Boolean.TRUE);
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 160 */     return null;
/*     */   }
/*     */   
/*     */   private String generateUrl(QrSurveyData qrData) {
/* 164 */     StringBuffer buffer = new StringBuffer();
/*     */     
/* 166 */     buffer.append(qrData.getBaseUrl());
/*     */     
/* 168 */     buffer.append(Messages.get("encuesta.qr.SELLER"));
/* 169 */     buffer.append(qrData.getSellerId());
/*     */     
/* 171 */     buffer.append(Messages.get("encuesta.qr.STORE"));
/* 172 */     buffer.append(qrData.getStoreCode());
/*     */     
/* 174 */     buffer.append(Messages.get("encuesta.qr.TRX"));
/* 175 */     buffer.append(qrData.getTrxTypeCode());
/*     */     
/* 177 */     buffer.append(Messages.get("encuesta.qr.TICKET"));
/* 178 */     buffer.append(qrData.getTicketId());
/*     */     
/* 180 */     if (qrData.getArticleGroup() != null) {
/* 181 */       buffer.append(Messages.get("encuesta.qr.GROUP"));
/* 182 */       buffer.append(qrData.getArticleGroup());
/*     */     } 
/*     */     
/* 185 */     buffer.append(Messages.get("encuesta.qr.DATE"));
/* 186 */     buffer.append(qrData.getTrxDate());
/*     */     
/* 188 */     return buffer.toString();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private boolean isRestaurant(RestaurantData restaurantData, String restaurantSection, String restaurantSku) {
/* 194 */     return (containsSpecificValue(restaurantData.getSeccion(), stringAsList(restaurantSection)) && 
/* 195 */       containsSpecificValue(restaurantData.getSku(), stringAsList(restaurantSku)));
/*     */   }
/*     */   
/*     */   private boolean containsSpecificValue(String keyValue, List values) {
/* 199 */     boolean valid = false;
/*     */     
/* 201 */     for (int i = 0; i < values.size(); i++) {
/* 202 */       logger.debug(values.get(i).toString());
/* 203 */       if (values.get(i).toString().compareTo(keyValue) == 0) {
/* 204 */         valid = true;
/*     */       }
/*     */     } 
/* 207 */     return valid;
/*     */   }
/*     */   
/*     */   private List stringAsList(String array) {
/* 211 */     String[] aux = array.split(",");
/* 212 */     List values = new ArrayList();
/*     */     
/* 214 */     for (int i = 0; i < aux.length; i++) {
/* 215 */       values.add(aux[i]);
/*     */     }
/* 217 */     return values;
/*     */   }
/*     */   
/*     */   private boolean validateBx(List items, String secciones) {
/* 221 */     boolean isItemBx = false;
/* 222 */     Iterator iteratorBX = items.iterator();
/* 223 */     while (iteratorBX.hasNext()) {
/* 224 */       ItemTicketLiverpool itemTicketLiverpool = iteratorBX.next();
/* 225 */       ItemLiverpool item = (ItemLiverpool)itemTicketLiverpool.getItem();
/* 226 */       if (item.getGroup() != null) {
/* 227 */         String value = item.getGroup().replaceFirst("^0*", "");
/*     */         
/* 229 */         if (secciones.lastIndexOf(value) != -1) {
/* 230 */           isItemBx = true;
/* 231 */           this.groupBx = value;
/*     */           
/*     */           break;
/*     */         } 
/*     */       } 
/*     */     } 
/* 237 */     return isItemBx;
/*     */   }
/*     */   
/*     */   private String getGroupByItem(TicketLiverpool ticketLiverpool) {
/* 241 */     String groupTmp = null;
/* 242 */     if (ticketLiverpool.getItems() != null && !ticketLiverpool.getItems().isEmpty()) {
/* 243 */       Iterator iteratorBX = ticketLiverpool.getItemsWithoutAnnulled().iterator();
/* 244 */       while (iteratorBX.hasNext()) {
/* 245 */         ItemTicketLiverpool itemTicketLiverpool = iteratorBX.next();
/* 246 */         ItemLiverpool item = (ItemLiverpool)itemTicketLiverpool.getItem();
/* 247 */         if (item.getGroup() != null) {
/* 248 */           groupTmp = item.getGroup().replaceFirst("^0*", "");
/*     */           break;
/*     */         } 
/*     */       } 
/*     */     } 
/* 253 */     return groupTmp;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\printer\GenerateQRSurveyRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */