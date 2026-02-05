/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.coupon;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.CrmLoyaltyRequestEicRedencion;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.CrmSiebelRequestEicRedencion;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.CrmCouponDilisa;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.promo.Coupon;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.text.ParseException;
/*     */ import java.text.SimpleDateFormat;
/*     */ import java.util.Date;
/*     */ import java.util.GregorianCalendar;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.ArrayUtils;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ValidateCouponRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  37 */   private static final Logger logger = Logger.getLogger(ValidateCouponRule.class);
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  41 */     (new ContextAssertions(context)).optional("itemEntryMethod", EntryMethodData.class)
/*  42 */       .mandatory("transaction", TicketLiverpool.class)
/*  43 */       .mandatory("storeOptions", StoreLiverpoolOptions.class)
/*  44 */       .optional("itemBarcode", String.class);
/*     */     
/*  46 */     String itemBarcode = context.getString("itemBarcode");
/*  47 */     if (itemBarcode == null) {
/*  48 */       return null;
/*     */     }
/*     */     
/*  51 */     boolean isLoyaltyGRAVTY = false;
/*     */     
/*  53 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */ 
/*     */     
/*  56 */     if (itemBarcode.length() == 28) {
/*  57 */       if (storeOptions != null && storeOptions.isLoyaltyGRAVTY()) {
/*  58 */         isLoyaltyGRAVTY = true;
/*     */       } else {
/*  60 */         throw BcBusinessExceptionFactory.create(11472);
/*     */       } 
/*     */     }
/*     */     
/*  64 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */ 
/*     */     
/*  67 */     if (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_TRADE_IN) && itemBarcode
/*  68 */       .length() == 43 && ticket
/*  69 */       .getTradeIn() != null) {
/*  70 */       throw BcBusinessExceptionFactory.create(11698);
/*     */     }
/*     */     
/*  73 */     if (itemBarcode.length() != 42 && itemBarcode.length() != 34 && itemBarcode
/*  74 */       .length() != 30 && !isLoyaltyGRAVTY) {
/*  75 */       return null;
/*     */     }
/*     */     
/*  78 */     EntryMethodData entryMethodData = (EntryMethodData)context.get("itemEntryMethod");
/*     */     
/*  80 */     int additionalSubType = ticket.getAdditionalSubType().getCode();
/*     */ 
/*     */     
/*  83 */     if (storeOptions != null && storeOptions.getUpcItunesList() != null && 
/*  84 */       Util.isPrepaidCardSku(itemBarcode.substring(0, 11), storeOptions.getUpcItunesList(), storeOptions
/*  85 */         .getSkuBlackHawk())) {
/*  86 */       return null;
/*     */     }
/*     */ 
/*     */     
/*  90 */     boolean isSiebel = false;
/*  91 */     boolean isLoyalty = false;
/*     */     
/*  93 */     String coupon = null;
/*  94 */     if (itemBarcode.length() == 34) {
/*  95 */       coupon = Util.convertirCodigoCrmSiebelNumerico(itemBarcode);
/*  96 */       isSiebel = true;
/*  97 */     } else if (itemBarcode.length() == 30) {
/*     */       
/*  99 */       coupon = Util.convertirCodigoCrmLoyaltyNumerico(itemBarcode);
/* 100 */       isLoyalty = true;
/* 101 */       if (coupon != null && coupon.equals(itemBarcode))
/*     */       {
/* 103 */         return null;
/*     */       }
/* 105 */     } else if (itemBarcode.length() == 42 || isLoyaltyGRAVTY) {
/* 106 */       coupon = itemBarcode;
/*     */     } 
/*     */     
/* 109 */     if (coupon == null && itemBarcode.length() != 42) {
/* 110 */       return null;
/*     */     }
/*     */     
/* 113 */     if (isSiebel || isLoyalty) {
/* 114 */       if (coupon != null) {
/* 115 */         String originalCoupon = StringUtils.substring(coupon, 0, coupon.length() - 1);
/* 116 */         if (!coupon.equals(Util.agregarDigitoStringCRM(originalCoupon))) {
/* 117 */           return null;
/*     */         }
/*     */       } 
/*     */ 
/*     */ 
/*     */       
/* 123 */       if (isSiebel && !storeOptions.isCrmSiebelEnabledRedencion()) {
/* 124 */         throw BcBusinessExceptionFactory.create(11365);
/*     */       }
/*     */ 
/*     */       
/* 128 */       if (isLoyalty && !storeOptions.isCrmLoyaltyEnabledRedencion()) {
/* 129 */         throw BcBusinessExceptionFactory.create(11364);
/*     */       }
/*     */ 
/*     */ 
/*     */       
/* 134 */       if (entryMethodData == null || !entryMethodData.is(EntryMethodData.SCNR)) {
/* 135 */         throw BcBusinessExceptionFactory.create(51226);
/*     */       }
/*     */       
/* 138 */       if (isSiebel) {
/* 139 */         if (!ticket.getType().is(TransactionSubtype.SALE)) {
/* 140 */           throw BcBusinessExceptionFactory.create(51227);
/*     */         }
/* 142 */         String[] excludedCrmSiebelTrxSubtypes = storeOptions.getExcludedCrmSiebelTrxSubtypes();
/* 143 */         if (excludedCrmSiebelTrxSubtypes != null && 
/* 144 */           ArrayUtils.contains((Object[])excludedCrmSiebelTrxSubtypes, String.valueOf(additionalSubType))) {
/* 145 */           throw BcBusinessExceptionFactory.create(51227);
/*     */         }
/*     */ 
/*     */         
/* 149 */         CrmSiebelRequestEicRedencion crmRequestEicRedencion = new CrmSiebelRequestEicRedencion();
/* 150 */         if (coupon != null) {
/* 151 */           crmRequestEicRedencion.setCliente(coupon.substring(0, 8));
/* 152 */           crmRequestEicRedencion.setCampaña(coupon.substring(8, 15));
/* 153 */           crmRequestEicRedencion.setOferta(coupon.substring(15, 22));
/* 154 */           crmRequestEicRedencion.setTratamiento(coupon.substring(22, 29));
/*     */         } 
/*     */         
/* 157 */         SimpleDateFormat formato = new SimpleDateFormat("ddMMyy");
/* 158 */         String fechaActual = formato.format(new Date());
/*     */ 
/*     */         
/* 161 */         String boleta = StringUtils.leftPad(ticket.getStoreCode(), 4, "0") + fechaActual + StringUtils.leftPad(ticket.getTerminalCode(), 3, "0") + StringUtils.leftPad(ticket.getDocNumber(), 4, "0");
/* 162 */         crmRequestEicRedencion.setBoleta(boleta);
/* 163 */         context.put("eicRequestType", new Integer(7));
/* 164 */         context.put("crmRequestSiebelRedencion", crmRequestEicRedencion);
/* 165 */         context.put("crmCouponBarcode", coupon);
/* 166 */         context.put("coupon", new Coupon());
/*     */         
/* 168 */         return null;
/* 169 */       }  if (isLoyalty) {
/* 170 */         if (!ticket.getType().is(TransactionSubtype.SALE) || ticket.isEmployeeTransaction()) {
/* 171 */           throw BcBusinessExceptionFactory.create(11355);
/*     */         }
/*     */         
/* 174 */         CrmLoyaltyRequestEicRedencion crmLoyaltyRequestEicRedencion = new CrmLoyaltyRequestEicRedencion();
/* 175 */         if (coupon != null) {
/* 176 */           crmLoyaltyRequestEicRedencion.setMemberNumber(coupon.substring(0, 8));
/* 177 */           crmLoyaltyRequestEicRedencion.setOriginOrderNumber(coupon.substring(8, 12));
/* 178 */           crmLoyaltyRequestEicRedencion.setProductNumber(coupon.substring(12, 19));
/* 179 */           crmLoyaltyRequestEicRedencion.setVoucherNumber(coupon.substring(19, 26));
/*     */         } 
/*     */         
/* 182 */         SimpleDateFormat formato = new SimpleDateFormat("ddMMyy");
/* 183 */         String fechaActual = formato.format(new Date());
/*     */ 
/*     */         
/* 186 */         String boleta = StringUtils.leftPad(ticket.getStoreCode(), 4, "0") + fechaActual + StringUtils.leftPad(ticket.getTerminalCode(), 3, "0") + StringUtils.leftPad(ticket.getDocNumber(), 4, "0");
/* 187 */         crmLoyaltyRequestEicRedencion.setBoleta(boleta);
/* 188 */         context.put("eicRequestType", new Integer(10));
/*     */         
/* 190 */         context.put("crmRequestLoyaltyRedencion", crmLoyaltyRequestEicRedencion);
/* 191 */         context.put("crmCouponBarcode", coupon);
/* 192 */         context.put("coupon", new Coupon());
/*     */       } 
/* 194 */     } else if (isLoyaltyGRAVTY) {
/*     */       
/* 196 */       if (ticket.getTxItems().size() == 0) {
/* 197 */         throw BcBusinessExceptionFactory.create(11275);
/*     */       }
/*     */       
/* 200 */       String formatoFecha = "ddMMyy";
/* 201 */       SimpleDateFormat formato = new SimpleDateFormat(formatoFecha);
/* 202 */       String fechaActual = formato.format(new Date());
/* 203 */       String memberIdCouponGRAVTY = coupon.substring(0, 12);
/* 204 */       String offerIdCouponGRAVTY = coupon.substring(12, 22);
/* 205 */       String fechaCouponGRAVTY = coupon.substring(22, 28);
/* 206 */       String tienda = StringUtils.leftPad((String)context.get("storeCode"), 4, "0");
/* 207 */       String terminal = StringUtils.leftPad((String)context.get("terminalCode"), 3, "0");
/* 208 */       String documento = StringUtils.leftPad(ticket.getDocNumber(), 4, "0");
/* 209 */       String h_bit_generated_id = tienda + terminal + documento;
/* 210 */       if (!validaFechaCorrecta(fechaCouponGRAVTY, formatoFecha)) {
/* 211 */         throw BcBusinessExceptionFactory.create(11512);
/*     */       }
/* 213 */       context.put("couponGRAVTY", coupon);
/* 214 */       context.put("couponGRAVTYMemberId", memberIdCouponGRAVTY);
/* 215 */       context.put("couponGRAVTYOfferId", offerIdCouponGRAVTY);
/* 216 */       context.put("couponGRAVTYFechaFinVigencia", fechaCouponGRAVTY);
/* 217 */       context.put("hBitSourceGenerated", h_bit_generated_id);
/* 218 */       context.put("eicRequestType", new Integer(83));
/* 219 */       logger.debug("couponGRAVTY identificado...  - couponGRAVTY: " + coupon + " - Fecha expiracion cupon GRAVTY: " + fechaCouponGRAVTY + " - GRAVTYMember_Id: " + memberIdCouponGRAVTY + " - GRAVTYOffer_Id: " + offerIdCouponGRAVTY);
/*     */ 
/*     */ 
/*     */       
/*     */       try {
/* 224 */         Date date1 = formato.parse(fechaActual);
/* 225 */         Date date2 = formato.parse(fechaCouponGRAVTY);
/* 226 */         if (date2.before(date1)) {
/* 227 */           throw BcBusinessExceptionFactory.create(11678);
/*     */         }
/* 229 */       } catch (ParseException e) {
/* 230 */         logger.error(e, e);
/* 231 */         throw BcBusinessExceptionFactory.create(11512);
/*     */       } 
/*     */ 
/*     */       
/* 235 */       CrmCouponDilisa crmCouponDilisa = new CrmCouponDilisa();
/* 236 */       crmCouponDilisa.setCouponBarCode(itemBarcode);
/* 237 */       crmCouponDilisa.setCouponId(offerIdCouponGRAVTY);
/* 238 */       crmCouponDilisa.setMemberIdCouponGRAVTY(memberIdCouponGRAVTY);
/* 239 */       crmCouponDilisa.setOfferIdCouponGRAVTY(offerIdCouponGRAVTY);
/* 240 */       crmCouponDilisa.sethBitGeneratedGRAVTY(h_bit_generated_id);
/*     */       
/* 242 */       context.put("crmCouponDilisa", crmCouponDilisa);
/*     */ 
/*     */       
/* 245 */       Coupon couponToPromo = new Coupon();
/* 246 */       couponToPromo.setId((String)context.get("couponGRAVTYOfferId"));
/* 247 */       context.put("coupon", couponToPromo);
/*     */     } 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 253 */     if (itemBarcode.length() == 42) {
/* 254 */       if (entryMethodData == null || !entryMethodData.is(EntryMethodData.SCNR)) {
/* 255 */         throw BcBusinessExceptionFactory.create(51226);
/*     */       }
/*     */ 
/*     */ 
/*     */       
/* 260 */       if (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_RESTAURANTE) || ticket
/* 261 */         .getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_DELIVERY) || ticket
/* 262 */         .isEmployeeTransaction() || !ticket.getType().is(TransactionSubtype.SALE)) {
/* 263 */         throw BcBusinessExceptionFactory.create(11353);
/*     */       }
/* 265 */       String[] excludedCrmTrxSubtypes = storeOptions.getExcludedCrmDilisaTrxSubtypes();
/* 266 */       if (excludedCrmTrxSubtypes != null && 
/* 267 */         ArrayUtils.contains((Object[])excludedCrmTrxSubtypes, String.valueOf(additionalSubType))) {
/* 268 */         throw BcBusinessExceptionFactory.create(11353);
/*     */       }
/*     */ 
/*     */       
/* 272 */       String prefix = storeOptions.getCrmCouponId();
/* 273 */       if (prefix == null || !itemBarcode.startsWith(prefix)) {
/* 274 */         throw BcBusinessExceptionFactory.create(51228);
/*     */       }
/*     */       
/* 277 */       String date = itemBarcode.substring(35, 41);
/* 278 */       if (Integer.parseInt(date) != 0) {
/* 279 */         SimpleDateFormat sdf = new SimpleDateFormat("yyMMdd");
/*     */         try {
/* 281 */           Date couponDate = sdf.parse(date);
/* 282 */           Date currentDate = GregorianCalendar.getInstance().getTime();
/* 283 */           if (currentDate.after(couponDate)) {
/* 284 */             throw BcBusinessExceptionFactory.create(51229);
/*     */           }
/* 286 */         } catch (ParseException e) {
/* 287 */           logger.error("Error parseando la fecha del cupón. Se permite seguir la validación");
/*     */         } 
/*     */       } 
/*     */ 
/*     */ 
/*     */       
/* 293 */       String originalCoupon = StringUtils.substring(itemBarcode, 0, itemBarcode.length() - 1);
/* 294 */       logger.debug("originalCoupon: " + originalCoupon);
/* 295 */       if (!itemBarcode.equals(Util.agregarDigitoCRM(originalCoupon))) {
/* 296 */         logger.debug("Lanzando digito verificador invalido ValidateCouponRule");
/* 297 */         throw BcBusinessExceptionFactory.create(51230);
/*     */       } 
/*     */ 
/*     */       
/* 301 */       List crmRenditionCoupon = ticket.getCrmRenditionCoupons();
/* 302 */       if (crmRenditionCoupon != null && crmRenditionCoupon.size() > 0) {
/* 303 */         for (int i = 0; i < crmRenditionCoupon.size(); i++) {
/* 304 */           CrmCouponDilisa crmCouponDilisa1 = crmRenditionCoupon.get(i);
/* 305 */           if (crmCouponDilisa1.getCouponBarCode().equalsIgnoreCase(itemBarcode)) {
/* 306 */             throw BcBusinessExceptionFactory.create(51231);
/*     */           }
/*     */         } 
/*     */       }
/*     */       
/* 311 */       String couponId = StringUtils.substring(itemBarcode, 32, 35);
/*     */ 
/*     */       
/* 314 */       CrmCouponDilisa crmCouponDilisa = new CrmCouponDilisa();
/* 315 */       crmCouponDilisa.setCouponBarCode(itemBarcode);
/* 316 */       crmCouponDilisa.setCouponId(couponId);
/* 317 */       context.put("crmCouponDilisa", crmCouponDilisa);
/*     */ 
/*     */       
/* 320 */       Coupon couponToPromo = new Coupon();
/* 321 */       couponToPromo.setId(couponId);
/* 322 */       context.put("coupon", couponToPromo);
/*     */     } 
/*     */     
/* 325 */     return null;
/*     */   }
/*     */   public boolean validaFechaCorrecta(String fecha, String formato) {
/*     */     try {
/* 329 */       SimpleDateFormat sdf = new SimpleDateFormat(formato);
/* 330 */       sdf.setLenient(false);
/* 331 */       Date fechaParseada = sdf.parse(fecha);
/* 332 */       return true;
/* 333 */     } catch (ParseException e) {
/* 334 */       return false;
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\coupon\ValidateCouponRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */