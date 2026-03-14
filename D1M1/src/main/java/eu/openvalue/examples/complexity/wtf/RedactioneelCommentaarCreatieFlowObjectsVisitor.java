//package eu.openvalue.examples.complexity.wtf;
//
//import com.company.creation.domain.BE.WorkflowStatus;
//import com.company.creation.domain.*;
//import com.company.creation.domain.comment.BEDossier;
//import com.company.creation.domain.comment.BERedactioneelDocument;
//import com.company.creation.domain.comment.BERedactioneelDocumentVersie;
//import com.company.creation.domain.comment.CommentaarBE;
//import com.company.creation.domain.legislation.BEMetadataConstants;
//import com.company.creation.domain.legislation.BEOnderdeelVersie;
//import com.company.creation.domain.legislation.BERegOnderdeelRef;
//import com.company.creation.helper.EventHelper;
//import com.company.creation.process.jurisprudence.NietApplicationPublicatieManager;
//import com.company.creation.process.links.LinkContext;
//import com.company.creation.process.links.LinkProcessor;
//import com.company.creation.process.links.strategy.*;
//import com.company.creation.utils.BEDomeinObjectUtils;
//import com.company.creation.utils.BEProcesInfoVeldUtil;
//import com.company.creation.utils.CreateLinkUtil;
//import com.company.exception.ObjectNotFoundException;
//import com.company.exception.PumaErrorMessages;
//import com.company.exception.PumaException;
//import com.company.exception.PumaExceptionErrorCodes;
//import com.company.storage.domain.constants.ContentConstants;
//import com.company.storage.domain.constants.ContentConstants.*;
//import com.company.storage.domain.links.Link;
//import com.company.storage.domain.links.QueryLink;
//import com.company.storage.domain.links.QueryLink.LinkCategoryEnum;
//import com.company.storage.domain.links.QueryLinkParser;
//import com.company.storage.domain.links.QuerylinkTokens;
//import com.company.storage.resource.MetadataResourceService;
//import com.companyx.container.constant.MetadataConstants;
//import com.companyx.domain.AbstractCompanyMetadataObject;
//import com.companyx.domain.AbstractPersistableCompanyDomeinObject;
//import com.companyx.domain.CompanyDomeinObject;
//import com.companyx.domain.comment.*;
//import com.companyx.domain.comment.service.CommentaarDomeinService;
//import com.companyx.domain.comment.service.CommentaarSearchService;
//import com.companyx.domain.enums.EenheidStatus;
//import com.companyx.domain.generator.CompanyObjectFactory;
//import com.companyx.domain.jurisprudence.NietPumaPublicatie;
//import com.companyx.domain.jurisprudence.RedactioneelDossier;
//import com.companyx.domain.legislation.*;
//import com.companyx.domain.querylink.QueryLinkService;
//import com.companyx.domain.service.ActionSource;
//import com.companyx.domain.service.DefaultServiceLocator;
//import com.companyx.domain.service.CompanyDomeinLocker;
//import com.companyx.domain.service.domein.JurisprudentieDomeinService;
//import com.companyx.domain.service.search.WetEnRegelgevingSearchService;
//import com.company.commonsutil.XPathUtil;
//import com.companyx.storage.auth.entity.DefaultWaarde;
//import com.companyx.storage.auth.service.DefaultWaardeService;
//import com.companyx.storage.entity.DefaultICLink;
//import com.companyx.storage.entity.DefaultICLinkPointer;
//import com.companyx.storage.entity.DefaultICRelation;
//import com.companyx.storage.entity.ICRelation;
//import com.companyx.storage.entity.event.EventType;
//import com.companyx.storage.enums.ICRelationType;
//import com.companyx.storage.enums.ICType;
//import com.companyx.storage.enums.LinkType;
//import com.companyx.storage.enums.OnderdeelrefType;
//import com.companyx.storage.resource.CommentaarType;
//import com.companyx.storage.resource.Uitgave;
//import com.companyx.storage.service.ICService;
//import com.companyx.storage.service.IcRelationStorageService;
//import com.companyx.storage.service.search.CommentaryCriteriaQueryService;
//import lombok.Getter;
//import lombok.Setter;
//import org.apache.commons.lang.BooleanUtils;
//import org.apache.commons.lang.StringUtils;
//import org.dom4j.Document;
//import org.dom4j.Element;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Scope;
//import org.springframework.stereotype.Component;
//
//import java.text.MessageFormat;
//import java.util.*;
//
//import static com.company.creation.utils.BEVerwijzingUtil.removeAnchor;
//import static com.company.storage.domain.constants.ContentConstants.*;
//
//@Component
//@Scope("prototype")
//public class RedactioneelCommentaarCreatieFlowObjectsVisitor extends BEVisitorImpl {
//
//    @Setter @Value("${com.company.import.cargo.III}") private boolean IsCargoIIIImport = false;
//    @Setter @Value("${com.company.import.cargo}") private boolean IsCargoImport = false;
//    @Setter @Value("${com.company.import.cargo.error.skip}") private boolean IsCargoErrorSkip = false;
//    @Setter @Value("${com.company.creation.general.CreateDummyVindplaats}") private boolean createDummyVindplaats = false;
//    @Autowired private LinkProcessor linkProcessor;
//    @Autowired private BwbVerwijzingProcessor bwbVerwijzingProcessor;
//    @Autowired private CommentaryCriteriaQueryService commentaryCriteriaQueryService;
//    @Autowired private CompanyObjectFactory companyObjectFactory;
//    @Autowired private ICService icService;
//    @Autowired private MetadataResourceService metadataResourceService;
//    @Autowired private CommentaarSearchService commentaarSearchService;
//    @Autowired private CommentaarDomeinService commentaarDomeinService;
//    @Autowired private JurisprudentieDomeinService jurisprudentieDomeinService;
//    @Autowired private IcRelationStorageService icRelationStorageService;
//    @Autowired private QueryLinkService queryLinkService;
//    @Autowired private BEOutgoingSingularLinkDao beOutgoingSingularLinkDao;
//    @Autowired private WetEnRegelgevingSearchService wetEnRegelgevingSearchService;
//    @Autowired private EventHelper eventHelper;
//    @Autowired private DefaultWaardeService defaultWaardeService;
//
//    @Autowired private RedactioneelDocumentVersieHelper rdvHelper;
//    @Autowired private RedactioneelDocumentHelper rdHelper;
//    @Autowired private DossierHelper dossierHelper;
//    @Autowired private OnderdeelVersieHelper ovHelper;
//    @Autowired private RegelingOnderdeelHelper roHelper;
//    @Autowired private CompanyDomeinLocker companyDomeinLocker;
//
//    @Getter @Setter private  Map<String, AbstractPersistableCompanyDomeinObject<?>> modifiedObjectsMap;
//    @Getter @Setter private Map<String, AbstractPersistableCompanyDomeinObject<?>> deletedCompanyObjects;
//    @Getter @Setter private  List<AbstractPersistableCompanyDomeinObject<?>> deletedCompanyModifiedObjects;
//    private CompanyDomeinObject<?> currentObject;
//    @Setter private WorkflowStatus workflowStatus = null;
//    @Setter @Getter private String filename = null;
//    @Getter @Setter private Dossier dossier = null;
//
//    private boolean onderdeelVersieContextObject = false;
//    private OnderdeelVersie currentOnderdeelVersie = null;
//
//    @Getter @Setter private  Map<CompanyDomeinObject<?>, List<Link>> linksToResolveAfterLastBE = new HashMap<>();
//
//    @Getter @Setter private Map<String, RedactioneelDocumentVersie> redactioneelDocumentVersieMapByPuid = new HashMap<>();
//    @Getter @Setter private  BECache beCache = null;
//
//    private Boolean samenhangInhoudProcessed = false;
//    private CommentaarBE be;
//
//    private boolean uitgaveThrown = false;
//
//    public RedactioneelCommentaarCreatieFlowObjectsVisitor() {
//        super();
//
//        setModifiedObjectsMap(new HashMap<>());
//        setDeletedCompanyModifiedObjects(new ArrayList<>());
//        setDeletedCompanyObjects(new HashMap<>());
//    }
//
//    public void save() {
//        for (AbstractPersistableCompanyDomeinObject<?> kdo : getModifiedObjects()) {
//            if (RedactioneelDocumentVersie.class.isAssignableFrom(kdo.getClass())) {
//                RedactioneelDocumentVersie aRedactioneelDocumentVersie = (RedactioneelDocumentVersie) kdo;
//                if (!IsCargoImport && !IsCargoIIIImport) {
//                    /** Wanneer het een cargo import is niet controleren op de commentaarnr's. */
//                    long commentaarType = aRedactioneelDocumentVersie.getMetadata().getCommentaarType();
//                    CommentaarType comType = metadataResourceService.getCommentaarType(commentaarType);
//
//                    if (comType.isAangehaakt()) {
//                        String commentaarNummer = commentaarSearchService.getCommentaarNummer(aRedactioneelDocumentVersie.getId());
//                        if (StringUtils.isEmpty(aRedactioneelDocumentVersie.getMetadata().getCommentaarNr())) {
//                            aRedactioneelDocumentVersie.getMetadata().setCommentaarNr(commentaarNummer);
//                        }
//                    }
//                }
//                getBeCache().getRedactioneelDocumentVersies().add(aRedactioneelDocumentVersie);
//            }
//
//            kdo.save();
//        }
//    }
//
//    @Override
//    public void visitBEDossier(BEDossier aBEDossier) {
//
//        // TBV cargo
//        if (dossier != null) {
//            return;
//        }
//
//        if (StringUtils.isNotBlank(aBEDossier.getProcesInfoVeld(BEProcesInfoVeld.ORACLE_ICID))) {
//            // check if it is context
//            if (StringUtils.isNotEmpty(aBEDossier.getProcesInfoVeld(BEProcesInfoVeld.IS_CONTEXT))
//                    && Boolean.parseBoolean(aBEDossier.getProcesInfoVeld(BEProcesInfoVeld.IS_CONTEXT))) {
//                Dossier aDossier = (Dossier) companyObjectFactory
//                        .getCompanyDomeinObject(
//                                Long.parseLong(aBEDossier.getProcesInfoVeld(BEProcesInfoVeld.ORACLE_ICID)));
//                this.dossier = aDossier;
//                getModifiedObjects().add(aDossier);
//                this.dossier.save();
//                currentObject = aDossier;
//            } else {
//                Dossier aDossier = (Dossier) companyObjectFactory.getCompanyDomeinObject(
//                                Long.parseLong(aBEDossier.getProcesInfoVeld(BEProcesInfoVeld.ORACLE_ICID)));
//                aBEDossier.update(aDossier);
//                // update
//                getModifiedObjects().add(aDossier);
//                currentObject = dossier;
//            }
//            // correctie oid
//        } else {
//            Dossier aDossier = aBEDossier.createOrGetDossier();
//
//            currentObject = aDossier;
//
//            getModifiedObjects().add(aDossier);
//
//            this.dossier = aDossier;
//            aDossier.save();
//        }
//    }
//
//    private boolean isContext(BEDomeinObject beDomeinObject) {
//        if (beDomeinObject.isContext()) {
//            return true;
//        }
//
//        String procesInfoVeld = beDomeinObject.getProcesInfoVeld(BEProcesInfoVeld.IS_CONTEXT);
//        if (StringUtils.isNotEmpty(procesInfoVeld) && Boolean.parseBoolean(procesInfoVeld)) {
//            return true;
//        }
//
//        BEPermission permission = beDomeinObject.getPermission();
//        return (permission == BEPermission.CONTEXT);
//    }
//
//    @Override
//    public void visitBERedactioneelDocumentVersie(BERedactioneelDocumentVersie aBERedactioneelDocumentVersie) {
//        // this.beDomeinObject = aBERedactioneelDocumentVersie;
//
//        if (isContext(aBERedactioneelDocumentVersie)) {
//            aBERedactioneelDocumentVersie.setContext(Boolean.TRUE);
//
//            if (StringUtils.isEmpty(aBERedactioneelDocumentVersie.getProcesInfoVeld(BEProcesInfoVeld.ORACLE_ICID))) {
//                log.warn("RDV is supposed to be context, but contains no IC ID! {}", aBERedactioneelDocumentVersie);
//            } else if (!aBERedactioneelDocumentVersie.hasEenheidStatus(EenheidStatus.NIEUW)) {
//
//                // Het enige wat gebeuren mag met een context ic:
//                // - Inritsen in de parent als deze geen context is.
//                if (aBERedactioneelDocumentVersie.getParent() != null &&
//                    !aBERedactioneelDocumentVersie.getParent().isContext() &&
//                    aBERedactioneelDocumentVersie.getParent() instanceof BERedactioneelDocumentVersie
//                ) {
//                    // Haal te ritsen rdv op uit DB. Hier dienen verder geen updates op uitgevoerd te worden.
//                    RedactioneelDocumentVersie aRedactioneelDocumentVersie = retrieveRedactioneelDocumentVersie(aBERedactioneelDocumentVersie);
//
//                    // Context ic's worden niet gelocked. Validatie hierop niet nodig.
//                    RedactioneelDocument aRedactioneelDocument = rdvHelper.getRedactioneelDocument(aRedactioneelDocumentVersie);
//                    resolveParentInclusies(aBERedactioneelDocumentVersie, aRedactioneelDocumentVersie,
//                        aRedactioneelDocument, false, true);
//                }
//
//                return;
//            }
//        }
//
//
//        // cleaning object and ophangpunt state for creator. (supporting multiple ophangpunten in BE )
//        // BEOnderdeelVersie is not in BE now! -> using explicit link.
//        if (!onderdeelVersieContextObject) {
//            currentObject = null;
//            // Niet bij cargoimport
//            if (!IsCargoIIIImport) {
//                currentOnderdeelVersie = null;
//            }
//        }
//
//        // Hier wetingangen en jurisprudentieingang verwijzen
//        bwbVerwijzingProcessor.processBWB(aBERedactioneelDocumentVersie);
//
//        for(BEOutgoingLink link : aBERedactioneelDocumentVersie.getOutgoingLinks()){
//            if(BEOutgoingSingularLink.class.isAssignableFrom(link.getClass()) && LinkCategoryEnum.COM_EXPLICIET_LINK.equals(link.getLinkCategory())){
//                Link aLink = beOutgoingSingularLinkDao.createLink((BEOutgoingSingularLink)link);
//                addLink(link.getBeDomeinObject(),aLink);
//            }
//        }
//
//
//        if (
//            !aBERedactioneelDocumentVersie.hasEenheidStatus(EenheidStatus.NIEUW) &&
//            StringUtils.isNotBlank(aBERedactioneelDocumentVersie.getProcesInfoVeld(BEProcesInfoVeld.ORACLE_ICID))
//        ) {
//            // correctie
//            correct(aBERedactioneelDocumentVersie);
//            return;
//        } else {
//            // TBV cargo extra validatieS!!!
//            if (!StringUtils.equals(aBERedactioneelDocumentVersie.getPuid(), aBERedactioneelDocumentVersie.getId())) {
//                MessageFormat error117 = new MessageFormat(PumaErrorMessages.ERROR117);
//                throw new PumaException(error117.format(new String[] { aBERedactioneelDocumentVersie.getPuid(),
//                        aBERedactioneelDocumentVersie.getId(), filename }));
//            } else if (getModifiedObjectsMap().get(aBERedactioneelDocumentVersie.getId()) != null) {
//                MessageFormat error116 = new MessageFormat(PumaErrorMessages.ERROR116);
//                throw new PumaException(error116.format(new String[] { aBERedactioneelDocumentVersie.getId(), filename }));
//            }
//
//            /**
//             * Extra controle wanneer aBERedactioneelDocumentversie al bestaat deze niet toevoegen en verder gaan met de
//             * volgende.
//             */
//            Long icid = commentaryCriteriaQueryService.getICIdByPuid(aBERedactioneelDocumentVersie.getPuid(), ICType.VLREDACTIONEELDOCUMENTVERSIE);
//
//            if (icid != null) {
//                if (IsCargoErrorSkip || IsCargoIIIImport) {
//                    aBERedactioneelDocumentVersie.setAlreadyExists(true);
//                    MessageFormat error106 = new MessageFormat(PumaErrorMessages.ERROR106);
//                    getBeCache().getWarningMessages().append(
//                            error106.format(new String[] { aBERedactioneelDocumentVersie.getPuid() }));
//                    return;
//                } else {
//                    /** Dubbele puids niet toegestaan binnen PuMa. */
//                    MessageFormat error109 = new MessageFormat(PumaErrorMessages.ERROR109);
//                    throw new PumaException(error109.format(new String[] { aBERedactioneelDocumentVersie.getPuid() }));
//                }
//            }
//
//            RedactioneelDocumentVersie aRedactioneelDocumentVersie = aBERedactioneelDocumentVersie.createRedactioneelDocumentVersie();
//
//            BEDomeinObjectUtils.updateNieuwswaardigheidDatum(aBERedactioneelDocumentVersie,aRedactioneelDocumentVersie);
//            // TBV cargo cache
//            redactioneelDocumentVersieMapByPuid.put(aRedactioneelDocumentVersie.getMetadata().getPuid(),
//                    aRedactioneelDocumentVersie);
//
//            if (StringUtils.isBlank(aRedactioneelDocumentVersie.getMetadata().getDossierId())
//                    && aRedactioneelDocumentVersie.getMetadata().getDossierIdsGekoppeld().isEmpty()) {
//                aRedactioneelDocumentVersie.getMetadata().setDossierId(dossier.getMetadata().getPuid());
//            } else if (!StringUtils.equals(aRedactioneelDocumentVersie.getMetadata().getDossierId(), dossier
//                    .getMetadata().getPuid())
//                    && !aRedactioneelDocumentVersie.getMetadata().getDossierIdsGekoppeld()
//                            .contains(dossier.getMetadata().getPuid())) {
//
//                throw new PumaException(PumaExceptionErrorCodes.INCORRECT_DOSSIERID_OR_DOSSIERIDGEKOPPELD,
//                        aRedactioneelDocumentVersie.getMetadata().getPuid());
//            }
//
//            /**
//             * check op aangehaakt commentaartype, als dat zo is dan moet er een onderdeelversie aanwezig zijn waaraan
//             * dit aangehaakt moet worden.
//             */
//            CommentaarType commentaarType = metadataResourceService.getCommentaarType(aRedactioneelDocumentVersie.getMetadata().getCommentaarType());
//
//            if (!commentaarType.isAangehaakt()
//                    && !StringUtils.isEmpty(aRedactioneelDocumentVersie.getMetadata().getCompanyAcroniem())) {
//                /** Companyacroniemen wordt leeggemaakt. */
//                aRedactioneelDocumentVersie.getMetadata().setCompanyAcroniem("");
//                String commentaartypeIsAangehaakt = commentaarType.isAangehaakt() + "";
//
//                MessageFormat error130 = new MessageFormat(PumaErrorMessages.ERROR130);
//
//                getBeCache().getWarningMessages().append(
//                        error130.format(new String[] { commentaarType.getDefaultTitel(), commentaartypeIsAangehaakt,
//                                aRedactioneelDocumentVersie.getMetadata().getCompanyAcroniem(),
//                                aRedactioneelDocumentVersie.getMetadata().getPuid(), this.filename }));
//            }
//
//            String omschrijvingKort = getUitgaveOmschrijving();
//
//            boolean hasAangehaaktLink = false;
//            for (BEOutgoingLink link : aBERedactioneelDocumentVersie.getOutgoingLinks()) {
//                if (link.getLinkCategory() == LinkCategoryEnum.COM_EXPLICIET_LINK) {
//                    hasAangehaaktLink = true;
//                    if (IsCargoErrorSkip || IsCargoIIIImport) {
//
//                        /**
//                         * De comexpliciet link moet starten met ql://expliciet wanneer dit niet het geval is vallen
//                         * ophangpunten uit.
//                         */
//                        if (!link.getQueryLinks().get(0).startsWith("ql://expliciet")) {
//                            throw new PumaException(PumaExceptionErrorCodes.EXPLICIT_QUERYLINK_NOT_CORRECT,
//                                    link.getQueryLinks().get(0).toString(), this.filename);
//                        }
//
//                        Long objectId = queryLinkService.resolveObjectId(StringUtils.substringBefore(link.getQueryLinks().get(0), "&"));
//                        if (objectId == null) {
//                            String[] vars = new String[] { omschrijvingKort, link.getLinkCategory().toString(),
//                                    aRedactioneelDocumentVersie.getMetadata().getPuid(),
//                                    this.dossier.getMetadata().getInhoudTitel(), link.getQueryLinks().get(0),
//                                    this.filename };
//
//                            MessageFormat error108 = new MessageFormat(PumaErrorMessages.ERROR108);
//                            getBeCache().getWarningMessages().append(error108.format(vars));
//                            hasAangehaaktLink = false;
//                        }
//                    }
//                    break;
//                }
//            }
//
//            if (commentaarType.isAangehaakt() && this.currentOnderdeelVersie == null && !hasAangehaaktLink) {
//                String[] vars = new String[] { omschrijvingKort, aRedactioneelDocumentVersie.getMetadata().getPuid(),
//                        commentaarType.getDefaultTitel(), this.dossier.getMetadata().getInhoudTitel(), this.filename };
//
//                MessageFormat error115 = new MessageFormat(PumaErrorMessages.ERROR115);
//
//                if (IsCargoErrorSkip || IsCargoIIIImport) {
//                    aRedactioneelDocumentVersie.delete();
//                    getBeCache().getPuidMapRedactioneelDocumentVersieRemovedAangehaaktCargo().put(
//                            aRedactioneelDocumentVersie.getMetadata().getPuid(), aRedactioneelDocumentVersie);
//                    getBeCache().getWarningMessages().append(error115.format(vars));
//                    currentObject = null;
//
//                    return;
//                } else {
//                    throw new PumaException(error115.format(vars));
//                }
//            } else {
//                currentObject = aRedactioneelDocumentVersie;
//                getModifiedObjects().add(aRedactioneelDocumentVersie);
//                getModifiedObjectsMap().put(aBERedactioneelDocumentVersie.getId(), aRedactioneelDocumentVersie);
//            }
//
//            if (commentaarType.isAangehaakt()
//                    && aBERedactioneelDocumentVersie.hasEenheidStatus(EenheidStatus.VERWIJDERD)) {
//                aRedactioneelDocumentVersie.getMetadata().setNietVanToepassing(true);
//            }
//            // omdat er geen oracle ic id gevonden is kunnen we er vanuit gaan dat dit document nieuw wordt toegevoegd
//            eventHelper.generateEvent(dossier, aRedactioneelDocumentVersie, EventType.TOEVOEGENREDACTIONEELDOCUMENT);
//
//            boolean hasHistorieLink = false;
//            // aangehaakt commentaar check op onderdeelversie
//
//            RedactioneelDocument aRedactioneelDocument = null;
//
//            if (this.currentOnderdeelVersie != null) {
//                if (commentaarType.isAangehaakt()) {
//                    // onderstaande moet alleen gebeuren als de redactioneeldocumentversie de parent in de BE is!
//                    // (samenhang)
//
//                    if (aBERedactioneelDocumentVersie.getParent() == null) {
//                        if (IsCargoErrorSkip) {
//                            ICRelation relation = new DefaultICRelation();
//                            relation.setICRelationType(ICRelationType.COMMENTAAROP);
//                            relation.setInboundIC(aRedactioneelDocumentVersie.getIC());
//                            relation.setOutboundIC(this.currentOnderdeelVersie.getIC());
//                            icRelationStorageService.checkIn(relation);
//                        } else {
//                            rdvHelper.addExplicietOnderdeelVersie(aRedactioneelDocumentVersie,this.currentOnderdeelVersie);
//                        }
//                    } else {
//                        if (IsCargoErrorSkip) {
//                            ICRelation relation = new DefaultICRelation();
//                            relation.setICRelationType(ICRelationType.INDIRECT);
//                            relation.setInboundIC(aRedactioneelDocumentVersie.getIC());
//                            relation.setOutboundIC(this.currentOnderdeelVersie.getIC());
//                            icRelationStorageService.checkIn(relation);
//                        } else {
//                            rdvHelper.addIndirectOnderdeelVersie(aRedactioneelDocumentVersie,this.currentOnderdeelVersie);
//                        }
//                    }
//                    aRedactioneelDocumentVersie.getMetadata().setCompanyAcroniem(
//                            this.currentOnderdeelVersie.getMetadata().getCompanyAcroniem());
//                }
//
//                // op het moment alleen historielink bij aangehaakt commentaar
//                // unlock gebaseerd op
//                String hasHistorieLinkPuid = null;
//                for (BEOutgoingLink link : aBERedactioneelDocumentVersie.getOutgoingLinks()) {
//                    if (link.getLinkCategory() == LinkCategoryEnum.WR_HISTORIE_LINK) {
//                        hasHistorieLink = true;
//                        QueryLinkParser qlp = new QueryLinkParser();
//                        QueryLink ql = qlp.parse(link.getQueryLinks().get(0));
//                        hasHistorieLinkPuid = ql.getParameters().get(QuerylinkTokens.PUID).get(0);
//                        break;
//                    }
//                }
//                if (hasHistorieLink) {
//                    RedactioneelDocumentVersie anHistorieRedactioneelDocumentVersie = findRedactioneelDocumentVersieDB(hasHistorieLinkPuid);
//                    if (anHistorieRedactioneelDocumentVersie.isLocked()) {
//                        validateIfLocked(anHistorieRedactioneelDocumentVersie, aBERedactioneelDocumentVersie);
//                        companyDomeinLocker.cancelLockObject(ActionSource.checkin(), anHistorieRedactioneelDocumentVersie);
//                    }
//
//                    // bij een historielink moet invariant opgehaald worden van de historie en ook gezet worden op de
//                    // nieuwe!
//                    rdvHelper.addRedactioneelDocument(aRedactioneelDocumentVersie,rdvHelper.getRedactioneelDocument(anHistorieRedactioneelDocumentVersie));
//                    aRedactioneelDocumentVersie.getMetadata().setDossierId(
//                            anHistorieRedactioneelDocumentVersie.getMetadata().getDossierId());
//                    aRedactioneelDocument = rdvHelper.getRedactioneelDocument(anHistorieRedactioneelDocumentVersie);
//
//                    // unlock historievarianten, alles gekoppeld aan dezelfde invariant
//                    for (RedactioneelDocumentVersie aRDV : rdHelper.getRedactioneelDocumentVersies(rdvHelper.getRedactioneelDocument(aRedactioneelDocumentVersie))) {
//                        if (aRDV.isLocked()) {
//                            validateIfLocked(aRDV, aBERedactioneelDocumentVersie);
//                            companyDomeinLocker.cancelLockObject(ActionSource.checkin(), aRDV);
//                            getModifiedObjects().add(aRDV);
//                        }
//                    }
//                }
//            }
//
//            if (aRedactioneelDocument == null) {
//                aRedactioneelDocument = aBERedactioneelDocumentVersie
//                        .createRedactioneelDocument(aRedactioneelDocumentVersie);
//                // koppeling aan invariant
//                rdvHelper.addRedactioneelDocument(aRedactioneelDocumentVersie,aRedactioneelDocument);
//                if (!IsCargoErrorSkip && !IsCargoIIIImport) {
//                    dossier.save();
//                }
//                if (StringUtils.isNotBlank(aRedactioneelDocument.getMetadata().getDossierId())) {
//                    aRedactioneelDocument.getMetadata().setDossierId(dossier.getMetadata().getPuid());
//                }
//
//                if (this.currentOnderdeelVersie != null) {
//                    aRedactioneelDocument.getMetadata().setCompanyAcroniem(
//                            this.currentOnderdeelVersie.getMetadata().getCompanyAcroniem());
//                }
//
//                if (aBERedactioneelDocumentVersie.getParent() != null) {
//                    resolveParentInclusies(aBERedactioneelDocumentVersie, aRedactioneelDocumentVersie,
//                            aRedactioneelDocument, false, false);
//                }
//
//                aRedactioneelDocument.save();
//
//                getModifiedObjects().add(aRedactioneelDocument);
//            } else {
//                if (aBERedactioneelDocumentVersie.getParent() != null) {
//                    resolveParentInclusies(aBERedactioneelDocumentVersie, aRedactioneelDocumentVersie,
//                            aRedactioneelDocument, hasHistorieLink, false);
//                }
//                // redactioneel document komt niet op de flow, dus dossierid of dossierid-gekoppeld zijn in dit geval
//                // dan gevuld met de dossiermetadata.
//                // validatie hierop
//                if (!StringUtils.equals(aRedactioneelDocument.getMetadata().getDossierId(), dossier.getMetadata()
//                        .getPuid())
//                        && !aRedactioneelDocument.getMetadata().getDossierIdsGekoppeld()
//                                .contains(dossier.getMetadata().getPuid())) {
//
//                    throw new PumaException(PumaExceptionErrorCodes.INCORRECT_DOSSIERID_OR_DOSSIERIDGEKOPPELD,
//                            aRedactioneelDocument.getMetadata().getPuid());
//                }
//            }
//            resolveInclusies(aBERedactioneelDocumentVersie, aRedactioneelDocumentVersie);
//
//            /** bepalen samenhanginhoud */
//            if (IsCargoErrorSkip || IsCargoIIIImport) {
//                if (this.dossier != null
//                        && aBERedactioneelDocumentVersie.getParent() == null
//                        && aRedactioneelDocumentVersie.getMetadata().getCommentaarType() == MetadataConstants.DEFAULT_COMMENTAARTYPE_SAMENHANGINHOUD) {
//                    dossier = (Dossier) companyObjectFactory.getCompanyDomeinObject(dossier.getId());
//                    if (this.dossierHelper.getIsEenRedactioneelDocument(this.dossier) != null) {
//                        dossierHelper.removeIsEenRedactioneelDocument(this.dossier,dossierHelper.getIsEenRedactioneelDocument(dossier));
//                    }
//                    dossier = (Dossier) companyObjectFactory.getCompanyDomeinObject(dossier.getId());
//
//                    boolean maakAutomatischTopSamenhang = defaultWaardeService.getDefaultWaardeValueBooleanInherit(dossier.getMetadata().getEigenaar(),
//                                                                                    dossier.getMetadata().getRedactioneleFormule(),
//                                                                                    DefaultWaarde.TOPSAMENHANG_AUTOMATISCH_AANMAKEN);
//
//                    if (dossierHelper.getIsEenRedactioneelDocument(this.dossier) == null && BooleanUtils.isNotFalse(maakAutomatischTopSamenhang)) {
//                        dossierHelper.addIsEenRedactioneelDocument(this.dossier,rdvHelper.getRedactioneelDocument(aRedactioneelDocumentVersie));
//                    }
//
//                    aRedactioneelDocumentVersie.save();
//                }
//            } else {
//                // IS_EEN alleen voor samenhanginhoud
//                if (this.dossier != null
//                        && aRedactioneelDocumentVersie.getMetadata().getCommentaarType() == MetadataConstants.DEFAULT_COMMENTAARTYPE_SAMENHANGINHOUD
//                        && !samenhangInhoudProcessed) {
//                    dossier = (Dossier) companyObjectFactory.getCompanyDomeinObject(dossier.getId());
//
//                    boolean maakAutomatischTopSamenhang = defaultWaardeService.getDefaultWaardeValueBooleanInherit(dossier.getMetadata().getEigenaar(),
//                            dossier.getMetadata().getRedactioneleFormule(),
//                            DefaultWaarde.TOPSAMENHANG_AUTOMATISCH_AANMAKEN);
//
//                    if (dossierHelper.getIsEenRedactioneelDocument(dossier) == null && BooleanUtils.isNotFalse(maakAutomatischTopSamenhang)) {
//                        dossierHelper.addIsEenRedactioneelDocument(dossier,rdvHelper.getRedactioneelDocument(aRedactioneelDocumentVersie));
//                        // pre save, because this document could be used to check a iseen relation sync metadata.
//                        aRedactioneelDocumentVersie.save();
//                        samenhangInhoudProcessed = true;
//                    }
//                }
//            }
//        }
//    }
//
//    // correctie
//    private void correct(BERedactioneelDocumentVersie aBERedactioneelDocumentVersie) {
//        RedactioneelDocumentVersie aRedactioneelDocumentVersie = retrieveRedactioneelDocumentVersie(aBERedactioneelDocumentVersie);
//
//        // validate if locked and if locked users are the same
//        validateIfLocked(aRedactioneelDocumentVersie, aBERedactioneelDocumentVersie);
//        validatePuid(aRedactioneelDocumentVersie, aBERedactioneelDocumentVersie);
//
//        /* genereer een event */
//
//        eventHelper.generateEvent(workflowStatus,dossier, aRedactioneelDocumentVersie);
//
//        Boolean removeOnderdeelRef = Boolean.FALSE;
//        Boolean removeChild = Boolean.FALSE;
//
//        CommentaarType commentaarType = metadataResourceService.getCommentaarType(Long
//                .parseLong((String) aBERedactioneelDocumentVersie.getMetadata().getAttribute(
//                        MetadataConstants.METADATA_ELEMENT_COMMENTAARTYPE, 0)));
//
//        if (aBERedactioneelDocumentVersie.getEenheidStatus() != null
//                && aBERedactioneelDocumentVersie.getEenheidStatus() == EenheidStatus.VERWIJDERD
//                && !commentaarType.isAangehaakt()) {
//            // check if status is to delete
//            if (aBERedactioneelDocumentVersie.getPermission() == null
//                    || aBERedactioneelDocumentVersie.getPermission() != BEPermission.EDIT_DELETE) {
//                throw new PumaException(PumaExceptionErrorCodes.CODE_WRONG_PERMISSION, aRedactioneelDocumentVersie.getMetadata().getPuid());
//            }
//
//            if (aBERedactioneelDocumentVersie.getParent() != null
//                    && (aBERedactioneelDocumentVersie.getParent().isContext() || aBERedactioneelDocumentVersie
//                            .getParent() != null
//                            && aBERedactioneelDocumentVersie.getParent().getPermission() == BEPermission.CONTEXT)) {
//                throw new PumaException(PumaExceptionErrorCodes.CODE_ONLY_CONTEXT_PARENT, aRedactioneelDocumentVersie.getMetadata().getPuid());
//            }
//
//            if (!StringUtils.equals(aRedactioneelDocumentVersie.getMetadata().getDossierId(), this.dossier
//                    .getMetadata().getPuid())) {
//                throw new PumaException(PumaExceptionErrorCodes.CODE_ONLY_COUPLED_TO_THIS_DOSSIER, aRedactioneelDocumentVersie.getMetadata().getPuid());
//            }
//
//            if (!aRedactioneelDocumentVersie.getMetadata().getDossierIdsGekoppeld().isEmpty()) {
//                MessageFormat error126 = new MessageFormat(PumaErrorMessages.ERROR126);
//                String aRedactioneelDocumentVersiePuid = aRedactioneelDocumentVersie.getMetadata().getPuid();
//                String dossierTitelsGekoppeld = getDossierTitelsGekoppeld(aRedactioneelDocumentVersie);
//                String companyAcroniem = aRedactioneelDocumentVersie.getMetadata().getCompanyAcroniem();
//                String inhoudstitel = aRedactioneelDocumentVersie.getMetadata().getInhoudstitel();
//                // TODO samenhang tonen
//                String[] messageParams = { aRedactioneelDocumentVersiePuid, dossierTitelsGekoppeld, companyAcroniem, inhoudstitel };
//                throw new PumaException(error126.format(messageParams));
//            }
//
//            for (BEDomeinObject object : aBERedactioneelDocumentVersie.getChildren()) {
//                if (isContext(object) || object.getPermission() != null
//                        && object.getPermission() == BEPermission.CONTEXT) {
//                    MessageFormat error127 = new MessageFormat(PumaErrorMessages.ERROR127);
//                    throw new PumaException(error127.format(new String[] { aRedactioneelDocumentVersie.getMetadata()
//                            .getPuid() }));
//                }
//                if (object.getEenheidStatus() == null || object.getEenheidStatus() != EenheidStatus.VERWIJDERD) {
//                    MessageFormat error128 = new MessageFormat(PumaErrorMessages.ERROR128);
//                    throw new PumaException(error128.format(new String[] { aRedactioneelDocumentVersie.getMetadata()
//                            .getPuid() }));
//                }
//            }
//
//            if (aBERedactioneelDocumentVersie.getParent() != null) {
//                // Er is een parent aanwezig dan meerdere validaties anders verwijderen van een simpele
//                // kernbeschrijving.
//
//                // Hier beginnen met het daadwerkelijk verwijderen van een ic. Er worden hier eerste een aantal
//                // validaties gedaan. Met
//                // name in context met aangehaakt commentaar en historie.
//                // UCs 1.86
//                boolean hasVorigeHistorischeVersie = rdvHelper.getVorigHistorischDocument(aRedactioneelDocumentVersie) != null;
//                boolean hasVolgendHistorischeVersie = !rdvHelper.getVolgendeHistorischeDocumenten(aRedactioneelDocumentVersie)
//                        .isEmpty();
//                int countIncluded = rdHelper.getRedactioneelDocumentVersiesInclusies(rdvHelper.getRedactioneelDocument(aRedactioneelDocumentVersie)).size();
//                // Ben ik de enige versie en wordt ik slecht eenmaal geincludeerd door de parent, dan mag ik verwijderd
//                // worden.
//                RedactioneelDocumentVersie parentRDV = (RedactioneelDocumentVersie) getModifiedObjectsMap().get(
//                        aBERedactioneelDocumentVersie.getParent().getId());
//                if (parentRDV == null) {
//                    parentRDV = (RedactioneelDocumentVersie) getDeletedCompanyObjects().get(
//                            aBERedactioneelDocumentVersie.getParent().getId());
//                }
//
//                RedactioneelDocument rd = rdvHelper.getRedactioneelDocument(aRedactioneelDocumentVersie);
//
//                Long nextParentHistorieOV = null;
//                Long childOV = null;
//                Long parentOV = null;
//                Long nextChildHistorieOV = null;
//                Boolean childIsIncluded = false;
//                if (this.currentOnderdeelVersie == null) {
//                    for (OnderdeelVersie ov : rdvHelper.getExplicietOnderdeelVersies(parentRDV)) {
//                        parentOV = ov.getId();
//                        break;
//                    }
//                    if (parentOV == null) {
//                        for (OnderdeelVersie ov : rdvHelper.getIndirectOnderdeelVersies(parentRDV)) {
//                            parentOV = ov.getId();
//                            break;
//                        }
//                    }
//                    for (OnderdeelVersie ov : rdvHelper.getIndirectOnderdeelVersies(aRedactioneelDocumentVersie)) {
//                        childOV = ov.getId();
//                        break;
//                    }
//                } else {
//                    parentOV = this.currentOnderdeelVersie.getId();
//                    childOV = parentOV;
//                }
//                if (!rdvHelper.getVolgendeHistorischeDocumenten(parentRDV).isEmpty()) {
//                    for (OnderdeelVersie ov : rdvHelper.getExplicietOnderdeelVersies(rdvHelper.getVolgendeHistorischeDocumenten(parentRDV).get(0))) {
//                        nextParentHistorieOV = ov.getId();
//                        break;
//                    }
//                    if (nextParentHistorieOV == null) {
//                        for (OnderdeelVersie ov : rdvHelper.getIndirectOnderdeelVersies(rdvHelper.getVolgendeHistorischeDocumenten(parentRDV).get(0))) {
//                            nextParentHistorieOV = ov.getId();
//                            break;
//                        }
//                    }
//                    if (rdvHelper.getRedactioneelDocumentInclusies(rdvHelper.getVolgendeHistorischeDocumenten(parentRDV).get(0))
//                            .contains(rd)) {
//                        childIsIncluded = true;
//                    }
//                }
//                if (!rdvHelper.getVolgendeHistorischeDocumenten(aRedactioneelDocumentVersie).isEmpty()) {
//                    for (OnderdeelVersie ov : rdvHelper.getExplicietOnderdeelVersies(rdvHelper.getVolgendeHistorischeDocumenten(aRedactioneelDocumentVersie).get(0))) {
//                        nextChildHistorieOV = ov.getId();
//                        break;
//                    }
//                    if (nextChildHistorieOV == null) {
//                        for (OnderdeelVersie ov : rdvHelper.getIndirectOnderdeelVersies(rdvHelper.getVolgendeHistorischeDocumenten(aRedactioneelDocumentVersie).get(0))) {
//                            nextChildHistorieOV = ov.getId();
//                            break;
//                        }
//                    }
//                }
//
//                // Er wordt een check op 0 gedaan, omdat inclusie al verwijderd is in de parent, want deze wordt eerder
//                // verwerkt dan de child.
//                if (!hasVorigeHistorischeVersie && !hasVolgendHistorischeVersie && countIncluded == 0) {
//                    removeOnderdeelRef = Boolean.TRUE;
//                    removeChild = Boolean.TRUE;
//                } else if (!hasVorigeHistorischeVersie && !hasVolgendHistorischeVersie && countIncluded > 0) {
//                    removeOnderdeelRef = Boolean.TRUE;
//                    removeChild = Boolean.FALSE;
//                } else if (childOV != null && parentOV != null && !childOV.equals(parentOV)) {
//                    // onderdeelref niet verwijderen
//                    removeOnderdeelRef = Boolean.FALSE;
//                    removeChild = Boolean.FALSE;
//                } else if (nextChildHistorieOV == null && nextParentHistorieOV != null && !childIsIncluded) {
//                    // onderdeelref verwijderen
//                    removeOnderdeelRef = Boolean.TRUE;
//                    removeChild = Boolean.FALSE;
//                } else if (nextChildHistorieOV != null && childOV == nextChildHistorieOV) {
//                    // onderdeelref niet verwijderen.
//                    removeOnderdeelRef = Boolean.FALSE;
//                    removeChild = Boolean.FALSE;
//                } else if (nextParentHistorieOV != null && parentOV != null && parentOV.equals(nextParentHistorieOV)) {
//                    // onderdeelref niet verwijderen.
//                    removeOnderdeelRef = Boolean.FALSE;
//                    removeChild = Boolean.FALSE;
//                } else if (nextParentHistorieOV == null && nextChildHistorieOV == null) {
//                    // onderdeelref verwijderen
//                    removeOnderdeelRef = Boolean.TRUE;
//                    removeChild = Boolean.FALSE;
//                } else if (nextChildHistorieOV != null && nextParentHistorieOV != null
//                        && nextChildHistorieOV == nextParentHistorieOV) {
//                    // onderdeelref verwijderen
//                    removeOnderdeelRef = Boolean.TRUE;
//                    removeChild = Boolean.FALSE;
//                } else {
//                    // onderdeelref niet verwijderen
//                    removeOnderdeelRef = Boolean.FALSE;
//                    removeChild = Boolean.FALSE;
//                }
//
//                if (removeOnderdeelRef) {
//                    List<Element> elements = XPathUtil.selectDescendantElements(parentRDV.getContent(), ContentConstants.ELEMENT_ONDERDEELREF);
//                    for (Element elem : elements) {
//                        if (elem.attributeValue("id").equals(aBERedactioneelDocumentVersie.getId())) {
//                            elem.detach();
//                        }
//                    }
//                    rdvHelper.removeInclusieRedactioneelDocument(parentRDV,rdvHelper.getRedactioneelDocument(aRedactioneelDocumentVersie));
//                }
//                if (!removeChild) {
//                    // De laatste versie in de historie. nvt verklaren
//                    // update the existing RedactioneelDossier with the updated one
//                    aBERedactioneelDocumentVersie.update(aRedactioneelDocumentVersie);
//                    aRedactioneelDocumentVersie.getMetadata().setNietVanToepassing(Boolean.TRUE);
//                }
//            } else {
//                // verwijderen van een kernbeschrijving.
//                boolean hasVolgendHistorischeVersie = !rdvHelper.getVolgendeHistorischeDocumenten(aRedactioneelDocumentVersie)
//                        .isEmpty();
//                if (!hasVolgendHistorischeVersie) {
//                    removeChild = Boolean.TRUE;
//                } else {
//                    removeChild = Boolean.FALSE;
//                    MessageFormat error120 = new MessageFormat(PumaErrorMessages.ERROR120);
//                    throw new PumaException(error120.format(new String[] { aRedactioneelDocumentVersie.getMetadata()
//                            .getPuid() }));
//                }
//            }
//        } else {
//            // update the existing RedactioneelDossier with the updated one
//            aBERedactioneelDocumentVersie.update(aRedactioneelDocumentVersie);
//
//            /* als een aangehaakt commentaar verwijderd word nietvantoepassing op true plaatsen */
//            if (aBERedactioneelDocumentVersie.getEenheidStatus() != null
//                    && aBERedactioneelDocumentVersie.getEenheidStatus() == EenheidStatus.VERWIJDERD
//                    && commentaarType.isAangehaakt()) {
//
//                aRedactioneelDocumentVersie.getMetadata().setNietVanToepassing(true);
//            }
//
//
//        }
//
//        if (removeChild) {
//            RedactioneelDocument rd = rdvHelper.getRedactioneelDocument(aRedactioneelDocumentVersie);
//            rdvHelper.removeRedactioneelDocument(aRedactioneelDocumentVersie,rd);
//            if (aRedactioneelDocumentVersie.hasInboundLinks()) {
//                MessageFormat error121 = new MessageFormat(PumaErrorMessages.ERROR121);
//                throw new PumaException(error121.format(new String[] { aRedactioneelDocumentVersie.getMetadata()
//                        .getPuid() }));
//            }
//
//            if (rdHelper.getRedactioneelDocumentVersies(rd).isEmpty() && rd.hasInboundLinks()) {
//                MessageFormat error122 = new MessageFormat(PumaErrorMessages.ERROR122);
//                throw new PumaException(error122.format(new String[] { aRedactioneelDocumentVersie.getMetadata().getPuid() }));
//            }
//            // aRedactioneelDocumentVersie.delete();
//            List<Element> listElements = XPathUtil.selectElements(aBERedactioneelDocumentVersie.getContentDocument()
//                    .getRootElement(), "//"+ELEMENT_ONDERDEELREF);
//            // controleer of de onderdeelrefs verwijderd worden.
//            boolean hasOnderdeelRefs = false;
//            // maken even een map.
//            Map<String, BEDomeinObject> map = new HashMap<>();
//            for (BEDomeinObject aDomeinObject : aBERedactioneelDocumentVersie.getChildren()) {
//                map.put(aDomeinObject.getId(), aDomeinObject);
//            }
//
//            for (Element elem : listElements) {
//                BEDomeinObject aDomeinObject = map.get(elem.attributeValue(ATTRIBUUT_ID));
//                if (aDomeinObject == null || aDomeinObject.getEenheidStatus() != EenheidStatus.VERWIJDERD) {
//                    hasOnderdeelRefs = true;
//                    break;
//                }
//            }
//
//            if (hasOnderdeelRefs) {
//                MessageFormat error118 = new MessageFormat(PumaErrorMessages.ERROR118);
//                throw new PumaException(error118.format(new String[] { aRedactioneelDocumentVersie.getMetadata()
//                        .getPuid() }));
//            }
//            int i = 0;
//            for (BEDomeinObject aBEDomeinObject : aBERedactioneelDocumentVersie.getChildren()) {
//                if (aBEDomeinObject instanceof BERedactioneelDocumentVersie) {
//                    i++;
//                }
//            }
//            if (rdvHelper.getRedactioneelDocumentInclusies(aRedactioneelDocumentVersie).size() != i) {
//                MessageFormat error119 = new MessageFormat(PumaErrorMessages.ERROR119);
//                throw new PumaException(error119.format(new String[] { aRedactioneelDocumentVersie.getMetadata()
//                        .getPuid() }));
//            }
//
//            if (aRedactioneelDocumentVersie.getIncomingLinks().isEmpty()) {
//                aRedactioneelDocumentVersie.delete();
//            }
//
//            if (rdHelper.getRedactioneelDocumentVersies(rd).isEmpty() && rd.getIncomingLinks().isEmpty()) {
//                if (dossierHelper.getIsEenRedactioneelDocument(dossier) != null && dossierHelper.getIsEenRedactioneelDocument(dossier).equals(rd)) {
//                    dossierHelper.removeIsEenRedactioneelDocument(dossier,rd);
//                }
//                rd.delete();
//            }
//            getDeletedCompanyObjects().put(aBERedactioneelDocumentVersie.getId(), aRedactioneelDocumentVersie);
//            currentObject = null;
//        } else {
//            // unlock historievarianten, alles gekoppeld aan dezelfde invariant
//            for (RedactioneelDocumentVersie aRDV : rdHelper.getRedactioneelDocumentVersies(rdvHelper.getRedactioneelDocument(aRedactioneelDocumentVersie))) {
//                if (aRDV.isLocked() && (!aRDV.getId().equals(aRedactioneelDocumentVersie.getId()))) {
//                    validateIfLocked(aRDV, aBERedactioneelDocumentVersie);
//                    companyDomeinLocker.cancelLockObject(ActionSource.checkin(), aRDV);
//                    getModifiedObjects().add(aRDV);
//                }
//            }
//
//            // verwijder alle links, deze worden opnieuw aangemaakt
//            aRedactioneelDocumentVersie.removeAllLinks();
//
//            // place the updated commentaar on a list of modified object, later on
//            // we will save all objects
//            currentObject = aRedactioneelDocumentVersie;
//
//            getModifiedObjects().add(aRedactioneelDocumentVersie);
//            getModifiedObjectsMap().put(aBERedactioneelDocumentVersie.getId(), aRedactioneelDocumentVersie);
//
//            // validatiecheck of dossierid / dossierid-gekoppeld overeenkomen met dossier
//            // dit voor zowel het redactioneel document alswel de redactioneeldocumentversie
//            if (!StringUtils.equals(aRedactioneelDocumentVersie.getMetadata().getDossierId(), dossier.getMetadata()
//                    .getPuid())
//                    && !aRedactioneelDocumentVersie.getMetadata().getDossierIdsGekoppeld()
//                            .contains(dossier.getMetadata().getPuid())) {
//
//                throw new PumaException(PumaExceptionErrorCodes.INCORRECT_DOSSIERID_OR_DOSSIERIDGEKOPPELD,
//                        aRedactioneelDocumentVersie.getMetadata().getPuid());
//            }
//
//            if (!StringUtils.equals(rdvHelper.getRedactioneelDocument(aRedactioneelDocumentVersie).getMetadata().getDossierId(),
//                    dossier.getMetadata().getPuid())
//                    && !rdvHelper.getRedactioneelDocument(aRedactioneelDocumentVersie).getMetadata().getDossierIdsGekoppeld()
//                            .contains(dossier.getMetadata().getPuid())) {
//
//                throw new PumaException(PumaExceptionErrorCodes.INCORRECT_DOSSIERID_OR_DOSSIERIDGEKOPPELD,
//                        aRedactioneelDocumentVersie.getMetadata().getPuid());
//            }
//
//            // inclusies in parent aanpassen!!!
//            if (!removeOnderdeelRef && aBERedactioneelDocumentVersie.getParent() != null
//                    && !aBERedactioneelDocumentVersie.getParent().isContext()
//                    && aBERedactioneelDocumentVersie.getParent() instanceof BERedactioneelDocumentVersie) {
//                RedactioneelDocument aRedactioneelDocument = rdvHelper.getRedactioneelDocument(aRedactioneelDocumentVersie);
//                resolveParentInclusies(aBERedactioneelDocumentVersie, aRedactioneelDocumentVersie,
//                        aRedactioneelDocument, false, true);
//            } else if (removeOnderdeelRef && aBERedactioneelDocumentVersie.getParent() != null
//                    && !aBERedactioneelDocumentVersie.getParent().isContext()
//                    && aBERedactioneelDocumentVersie.getParent() instanceof BERedactioneelDocumentVersie) {
//                RedactioneelDocumentVersie parentRDV = (RedactioneelDocumentVersie) getModifiedObjectsMap().get(
//                        aBERedactioneelDocumentVersie.getParent().getId());
//                rdvHelper.removeInclusieRedactioneelDocument(parentRDV,rdvHelper.getRedactioneelDocument(aRedactioneelDocumentVersie));
//            }
//
//            List<Element> onderdeelRefs = aBERedactioneelDocumentVersie.getContentDocument().getRootElement().elements(ContentConstants.ELEMENT_ONDERDEELREF);
//
//            // Als de procesinfoveld waarde 'GEEN_INCLUSIES_RESOLVEN' op ja staat dit niet doen! (word gebruikt bij opvoeren van ROQ's in initiator.
//
//            if(!(BEProcesInfoVeldUtil.hasProcesInfoVeld(be.getProcesInfoVelden(),BEProcesInfoVeld.GEEN_INCLUSIES_RESOLVEN) &&
//                    org.apache.commons.lang3.BooleanUtils.toBoolean(BEProcesInfoVeldUtil.getWaarde(be.getProcesInfoVelden(), BEProcesInfoVeld.GEEN_INCLUSIES_RESOLVEN)))) {
//                rdvHelper.removeAllInclusies(aRedactioneelDocumentVersie);
//                resolveInclusies(aBERedactioneelDocumentVersie, aRedactioneelDocumentVersie);
//            }
//
//            // bepaal of een aanhaakpunt indirect of commentaarop moet zijn.
//            // bepaal parent
//            if (aBERedactioneelDocumentVersie.getParent() != null && !aBERedactioneelDocumentVersie.getParent().isContext()) {
//                RedactioneelDocumentVersie parentRDV = (RedactioneelDocumentVersie) getModifiedObjectsMap().get(aBERedactioneelDocumentVersie.getParent().getId());
//               rdvHelper.determineAndReplaceTypeOphangpunt(aRedactioneelDocumentVersie,true, metadataResourceService.getCommentaarType(parentRDV.getMetadata().getCommentaarType()));
//            } else {
//                rdvHelper.determineAndReplaceTypeOphangpunt(aRedactioneelDocumentVersie,false, null);
//            }
//
//            // bepalen samenhanginhoud
//            // IS_EEN alleen voor samenhanginhoud
//            if (this.dossier != null
//                    && aRedactioneelDocumentVersie.getMetadata().getCommentaarType().equals(MetadataConstants.DEFAULT_COMMENTAARTYPE_SAMENHANGINHOUD)) {
//                dossier = (Dossier) companyObjectFactory.getCompanyDomeinObject(dossier.getId());
//
//                //  RV: Null pointer fix
//                boolean maakAutomatischTopSamenhang = false;
//                Boolean maakAutomatischTopSamenhangParam = defaultWaardeService.getDefaultWaardeValueBooleanInherit(dossier.getMetadata().getEigenaar(),
//                        dossier.getMetadata().getRedactioneleFormule(),
//                        DefaultWaarde.TOPSAMENHANG_AUTOMATISCH_AANMAKEN);
//
//                if (maakAutomatischTopSamenhangParam != null) {
//                    maakAutomatischTopSamenhang = maakAutomatischTopSamenhangParam;
//                }
//
//                if (dossierHelper.getIsEenRedactioneelDocument(this.dossier) == null && BooleanUtils.isNotFalse(maakAutomatischTopSamenhang)) {
//                    dossierHelper.addIsEenRedactioneelDocument(dossier,rdvHelper.getRedactioneelDocument(aRedactioneelDocumentVersie));
//                    // pre save, because this document could be used to check a iseen relation sync metadata.
//                    aRedactioneelDocumentVersie.save();
//                }
//            }
//        }
//    }
//
//    private RedactioneelDocumentVersie retrieveRedactioneelDocumentVersie(
//            BERedactioneelDocumentVersie aBERedactioneelDocumentVersie) throws ObjectNotFoundException {
//        RedactioneelDocumentVersie aRedactioneelDocumentVersie = null;
//        try {
//            long icid = Long.parseLong(aBERedactioneelDocumentVersie.getProcesInfoVeld(BEProcesInfoVeld.ORACLE_ICID));
//            aRedactioneelDocumentVersie = (RedactioneelDocumentVersie) companyObjectFactory.getCompanyDomeinObject(icid);
//        } catch (ObjectNotFoundException e) {
//            String titel = aBERedactioneelDocumentVersie.getMetadata().getAttributeString(MetadataConstants.METADATA_ELEMENT_INHOUDSTITEL);
//            e.setObjectName(titel);
//            throw e;
//        }
//        return aRedactioneelDocumentVersie;
//    }
//
//    private String getDossierTitelsGekoppeld(RedactioneelDocumentVersie aRedactioneelDocumentVersie) {
//        List<String> dossierPuids = aRedactioneelDocumentVersie.getMetadata().getDossierIdsGekoppeld();
//        List<String> dossierTitles = new ArrayList<>();
//        for (String puid : dossierPuids) {
//            String dossierTitle = commentaarSearchService.getDossierTitleByPuid(puid);
//            dossierTitles.add(dossierTitle);
//        }
//        return StringUtils.join(dossierTitles.toArray(), ",");
//    }
//
//    private void resolveParentInclusies(BERedactioneelDocumentVersie aBERedactioneelDocumentVersie,
//            RedactioneelDocumentVersie aRedactioneelDocumentVersie, RedactioneelDocument aRedactioneelDocument,
//            boolean hasHistorie, boolean isContext) {
//
//
//        BERegOnderdeelRef onderdeelRef = aBERedactioneelDocumentVersie.getParent().getRegOnderdeelRefs()
//                .get(aBERedactioneelDocumentVersie.getId());
//        if (onderdeelRef != null) {
//            if (getModifiedObjectsMap().get(aBERedactioneelDocumentVersie.getParent().getId()) == null) {
//                if (!hasHistorie) {
//                    MessageFormat error172 = new MessageFormat(PumaErrorMessages.ERROR172);
//                    throw new PumaException(error172.format(new String[] { onderdeelRef.getId(),
//                            aBERedactioneelDocumentVersie.getParent().getId() }));
//                }
//            } else {
//                RedactioneelDocumentVersie parent = (RedactioneelDocumentVersie) getModifiedObjectsMap().get(
//                        aBERedactioneelDocumentVersie.getParent().getId());
//                if (!isContext) {
//                    Set<String> dossierIdsGekoppeld = new HashSet<>();
//                    dossierIdsGekoppeld.addAll(aRedactioneelDocumentVersie.getMetadata().getDossierIdsGekoppeld());
//                    dossierIdsGekoppeld.addAll(parent.getMetadata().getDossierIdsGekoppeld());
//
//                    aRedactioneelDocumentVersie.getMetadata().getDossierIdsGekoppeld().clear();
//                    aRedactioneelDocumentVersie.getMetadata().getDossierIdsGekoppeld().addAll(dossierIdsGekoppeld);
//                    aRedactioneelDocumentVersie.getMetadata().setModified(true);
//
//                    aRedactioneelDocument.getMetadata().getDossierIdsGekoppeld().clear();
//                    aRedactioneelDocument.getMetadata().getDossierIdsGekoppeld().addAll(dossierIdsGekoppeld);
//                    aRedactioneelDocument.getMetadata().setModified(true);
//                }
//                rdvHelper.addInclusieRedactioneelDocument(parent,aRedactioneelDocument, onderdeelRef.getVolgorde());
//                // aanpassen onderdeelref id
//                Document doc = parent.getContent();
//                List<Element> elements = doc.getRootElement().elements(ELEMENT_ONDERDEELREF);
//                if (elements.size() > onderdeelRef.getVolgorde()) {
//                    elements.get(onderdeelRef.getVolgorde()).addAttribute(ATTRIBUUT_ID,
//                            aRedactioneelDocument.getMetadata().getPuid());
//                    elements.get(onderdeelRef.getVolgorde()).addAttribute(ATTRIBUUT_REFTITEL,
//                            aRedactioneelDocumentVersie.getMetadata().getInhoudstitel());
//
//                    if (StringUtils.isNotEmpty(aBERedactioneelDocumentVersie
//                            .getProcesInfoVeld(BEProcesInfoVeld.CHECKIN_ONDERDEELREF_BASE + "href"))) {
//                        elements.get(onderdeelRef.getVolgorde()).addAttribute(
//                                "reftype",
//                                aBERedactioneelDocumentVersie
//                                        .getProcesInfoVeld(BEProcesInfoVeld.CHECKIN_ONDERDEELREF_BASE + "reftype"));
//                        elements.get(onderdeelRef.getVolgorde()).addAttribute(
//                                "expand",
//                                aBERedactioneelDocumentVersie
//                                        .getProcesInfoVeld(BEProcesInfoVeld.CHECKIN_ONDERDEELREF_BASE + "expand"));
//                        elements.get(onderdeelRef.getVolgorde()).addAttribute(
//                                "commentaar",
//                                aBERedactioneelDocumentVersie
//                                        .getProcesInfoVeld(BEProcesInfoVeld.CHECKIN_ONDERDEELREF_BASE + "commentaar"));
//                        elements.get(onderdeelRef.getVolgorde()).addAttribute(
//                                "tochierarchie",
//                                aBERedactioneelDocumentVersie
//                                        .getProcesInfoVeld(BEProcesInfoVeld.CHECKIN_ONDERDEELREF_BASE + "tochierarchie"));
//                        elements.get(onderdeelRef.getVolgorde()).addAttribute(
//                                "alleenmetcommentaar",
//                                aBERedactioneelDocumentVersie
//                                        .getProcesInfoVeld(BEProcesInfoVeld.CHECKIN_ONDERDEELREF_BASE + "alleenmetcommentaar"));
//                        elements.get(onderdeelRef.getVolgorde()).addAttribute(
//                                "href",
//                                aBERedactioneelDocumentVersie
//                                        .getProcesInfoVeld(BEProcesInfoVeld.CHECKIN_ONDERDEELREF_BASE + "href"));
//                    }
//                }
//            }
//        }
//    }
//
//    @Override
//    public void visitCommentaarBE(CommentaarBE commentaarBE) {
//        this.be = commentaarBE;
//    }
//
//    private void resolveInclusies(BERedactioneelDocumentVersie aBERedactioneelDocumentVersie,
//            RedactioneelDocumentVersie aRedactioneelDocumentVersie) {
//        // aangezien er nu ook onderdeelref in de content kunnen staan die een inclusie kunnen hebben naar
//        // jurisprudentie etc,
//        // moet daar ook een inclusie voor aangemaakt worden.
//        Document doc = aRedactioneelDocumentVersie.getContent();
//        List<Element> elements = doc.getRootElement().elements(ELEMENT_ONDERDEELREF);
//
//        Set<String> childs = new HashSet<>();
//        Map<String, BEDomeinObject> map = new HashMap<>();
//        for (BEDomeinObject child : aBERedactioneelDocumentVersie.getChildren()) {
//            childs.add(child.getId());
//            map.put(child.getId(), child);
//        }
//
//        for (Element elem : elements) {
//            String omschrijvingKort = getUitgaveOmschrijving();
//
//            if (elem.attributeValue(ATTRIBUUT_REFTYPE).equals(OnderdeelrefType.JURISPRUDENTIE_DOSSIER.stringValue())) {
//                // Controle of vindplaats opgenomen is binnen application, zo niet dan npp aanmaken.
//                Long objectId = queryLinkService.resolveObjectId(elem.attributeValue(ATTRIBUUT_HREF));
//                if (objectId == null && (IsCargoErrorSkip || IsCargoIIIImport)) {
//                    String[] vars = { omschrijvingKort, this.dossier.getMetadata().getInhoudTitel(), elem.attributeValue(ATTRIBUUT_HREF), this.filename };
//
//                    MessageFormat error132 = new MessageFormat(PumaErrorMessages.ERROR132);
//                    getBeCache().getWarningMessages().append(error132.format(vars));
//                    elem.detach();
//
//                    // pas de posities aan in aBERedactioneelDocumentVersie.getRegOnderdeelRefs()
//                    int volgorde = aBERedactioneelDocumentVersie.getRegOnderdeelRefs().get(elem.attributeValue(ATTRIBUUT_ID))
//                            .getVolgorde();
//                    for (BERegOnderdeelRef ref : aBERedactioneelDocumentVersie.getRegOnderdeelRefs().values()) {
//                        if (ref.getVolgorde() > volgorde) {
//                            ref.setVolgorde(ref.getVolgorde() - 1);
//                        }
//                    }
//                    aBERedactioneelDocumentVersie.getRegOnderdeelRefs().remove(elem.attributeValue(ATTRIBUUT_ID));
//                } else if (objectId == null) {
//                    MessageFormat error133 = new MessageFormat(PumaErrorMessages.ERROR133);
//                    throw new PumaException(error133.format(new String[] { elem.attributeValue(ATTRIBUUT_HREF) }));
//                } else {
//
//                    CompanyDomeinObject<?> kdo = companyObjectFactory.getCompanyDomeinObject(elem.attributeValue(ATTRIBUUT_HREF));
//
//                    if (NietPumaPublicatie.class.isAssignableFrom(kdo.getClass())) {
//                        if (IsCargoErrorSkip || IsCargoIIIImport) {
//                            String[] vars = new String[] { omschrijvingKort,
//                                    this.dossier.getMetadata().getInhoudTitel(), elem.attributeValue(ATTRIBUUT_HREF),
//                                    this.filename };
//
//                            MessageFormat error132 = new MessageFormat(PumaErrorMessages.ERROR132);
//                            getBeCache().getWarningMessages().append(error132.format(vars));
//                            elem.detach();
//
//                            // pas de posities aan in aBERedactioneelDocumentVersie.getRegOnderdeelRefs()
//                            int volgorde = aBERedactioneelDocumentVersie.getRegOnderdeelRefs()
//                                    .get(elem.attributeValue(ATTRIBUUT_ID)).getVolgorde();
//                            for (BERegOnderdeelRef ref : aBERedactioneelDocumentVersie.getRegOnderdeelRefs().values()) {
//                                if (ref.getVolgorde() > volgorde) {
//                                    ref.setVolgorde(ref.getVolgorde() - 1);
//                                }
//                            }
//                            aBERedactioneelDocumentVersie.getRegOnderdeelRefs().remove(elem.attributeValue(ATTRIBUUT_ID));
//                        } else {
//                            MessageFormat error133 = new MessageFormat(PumaErrorMessages.ERROR133);
//                            throw new PumaException(error133.format(new String[] { elem.attributeValue(ATTRIBUUT_HREF) }));
//                        }
//                    } else if (RedactioneelDossier.class.isAssignableFrom(kdo.getClass())) {
//                        /*
//                         * hier het redactioneeldossier waar naar verwezen word 'touchen' zodat dit een levering kan
//                         * triggeren op online
//                         */
//                        RedactioneelDossier rd = (RedactioneelDossier) kdo;
//                        rd.getMetadata().setLaatstVeranderdDoor(MetadataConstants.DEFAULT_CMSSERVICES_USER);
//                        rd.getMetadata().setLaatstVeranderdOp(new Date(System.currentTimeMillis()));
//                        rd.save();
//
//                        try {
//                            rdvHelper.addInclusieRefCompanyDomeinObject(aRedactioneelDocumentVersie,rd,
//                                    aBERedactioneelDocumentVersie.getRegOnderdeelRefs().get(elem.attributeValue(ATTRIBUUT_ID))
//                                            .getVolgorde());
//                            elem.addAttribute(ATTRIBUUT_ID, rd.getMetadata().getPuid());
//                            elem.addAttribute(ATTRIBUUT_REFTITEL, rd.getMetadata().getVindplaats());
//                        } catch (PumaException pe) {
//                            getBeCache().getWarningMessages().append(pe.getMessage());
//                            elem.detach();
//
//                            // pas de posities aan in aBERedactioneelDocumentVersie.getRegOnderdeelRefs()
//                            int volgorde = aBERedactioneelDocumentVersie.getRegOnderdeelRefs()
//                                    .get(elem.attributeValue(ATTRIBUUT_ID)).getVolgorde();
//                            for (BERegOnderdeelRef ref : aBERedactioneelDocumentVersie.getRegOnderdeelRefs().values()) {
//                                if (ref.getVolgorde() > volgorde) {
//                                    ref.setVolgorde(ref.getVolgorde() - 1);
//                                }
//                            }
//                            aBERedactioneelDocumentVersie.getRegOnderdeelRefs().remove(elem.attributeValue(ATTRIBUUT_ID));
//                        }
//                    } else {
//                        MessageFormat error133 = new MessageFormat(PumaErrorMessages.ERROR133);
//                        throw new PumaException(error133.format(new String[] { elem.attributeValue(ATTRIBUUT_HREF) }));
//                    }
//                }
//            } else if (elem.attributeValue(ATTRIBUUT_REFTYPE).equals(OnderdeelrefType.COMMENTAAR.stringValue())
//                    || elem.attributeValue(ATTRIBUUT_REFTYPE).equals(OnderdeelrefType.VAKLITERATUUR.stringValue())) {
//                if (childs.contains(elem.attributeValue(ATTRIBUUT_ID))) {
//
//                } else if (aBERedactioneelDocumentVersie.getRegOnderdeelRefs().get(elem.attributeValue(ATTRIBUUT_ID))
//                        .isAfgesplitst()) {
//                    RedactioneelDocumentVersie rdv = redactioneelDocumentVersieMapByPuid.get(elem.attributeValue(ATTRIBUUT_ID));
//                    if (rdv == null) {
//                        rdv = findRedactioneelDocumentVersieDB(elem.attributeValue(ATTRIBUUT_ID));
//                    }
//                    rdvHelper.addInclusieRedactioneelDocument(aRedactioneelDocumentVersie,rdvHelper.getRedactioneelDocument(rdv),
//                            aBERedactioneelDocumentVersie.getRegOnderdeelRefs().get(elem.attributeValue(ATTRIBUUT_ID))
//                                    .getVolgorde());
//                    elem.addAttribute(ATTRIBUUT_ID, rdvHelper.getRedactioneelDocument(rdv).getMetadata().getPuid());
//                    elem.addAttribute(ATTRIBUUT_REFTITEL, rdv.getMetadata().getInhoudstitel());
//                } else {
//                    RedactioneelDocument rd = findRedactioneelDocumentDB(elem.attributeValue(ATTRIBUUT_ID));
//                    if (rd == null) {
//                        RedactioneelDocumentVersie rdv = redactioneelDocumentVersieMapByPuid.get(elem
//                                .attributeValue(ATTRIBUUT_ID));
//                        rdv = null;
//                        if (rdv == null) {
//                            rdv = findRedactioneelDocumentVersieDB(elem.attributeValue(ATTRIBUUT_ID));
//                        }
//                        if (rdv == null) {
//                            rdv = redactioneelDocumentVersieMapByPuid.get(elem.attributeValue(ATTRIBUUT_ID));
//                        }
//                        if (rdv != null) {
//                            if (IsCargoErrorSkip || IsCargoIIIImport) {
//                                RedactioneelDocumentVersie rdvRemoved = getBeCache()
//                                        .getPuidMapRedactioneelDocumentVersieRemovedAangehaaktCargo().get(
//                                                elem.attributeValue(ATTRIBUUT_ID));
//                                if (rdvRemoved != null) {
//                                    elem.detach();
//
//                                    // pas de posities aan in aBERedactioneelDocumentVersie.getRegOnderdeelRefs()
//                                    int volgorde = aBERedactioneelDocumentVersie.getRegOnderdeelRefs()
//                                            .get(elem.attributeValue(ATTRIBUUT_ID)).getVolgorde();
//                                    for (BERegOnderdeelRef ref : aBERedactioneelDocumentVersie.getRegOnderdeelRefs()
//                                            .values()) {
//                                        if (ref.getVolgorde() > volgorde) {
//                                            ref.setVolgorde(ref.getVolgorde() - 1);
//                                        }
//                                    }
//                                    aBERedactioneelDocumentVersie.getRegOnderdeelRefs().remove(
//                                            elem.attributeValue(ATTRIBUUT_ID));
//
//                                } else {
//                                    rdvHelper
//                                            .addInclusieRedactioneelDocument(aRedactioneelDocumentVersie,
//                                                    rdvHelper.getRedactioneelDocument(rdv),
//                                                    aBERedactioneelDocumentVersie.getRegOnderdeelRefs()
//                                                            .get(elem.attributeValue(ATTRIBUUT_ID)).getVolgorde());
//
//                                    // check op koppeling
//                                    if (!StringUtils.equals(rdvHelper.getRedactioneelDocument(rdv).getMetadata().getDossierId(),
//                                            dossier.getMetadata().getPuid())
//                                            && !rdv.getMetadata().getDossierIdsGekoppeld()
//                                                    .contains(dossier.getMetadata().getPuid())) {
//                                        // [WGJN] hier moeten we het desbetreffende document koppelen en inclusies
//                                        // aanleggen etc.!!!
//                                        /* Extra check op creatie=Ja */
//                                        CommentaarType commentaarType = metadataResourceService.getCommentaarType(rdv.getMetadata().getCommentaarType());
//                                        if (!commentaarType.isCreatie()) {
//                                            String[] array = new String[] { elem.attributeValue(ATTRIBUUT_ID),
//                                                    currentObject.getMetadata().getPuid(),
//                                                    elem.attributeValue(ATTRIBUUT_HREF), this.filename };
//                                            MessageFormat error113 = new MessageFormat(PumaErrorMessages.ERROR113);
//                                            throw new PumaException(error113.format(array));
//                                        }
//
//                                        List<Long> list = new ArrayList<>();
//                                        list.add(rdv.getId());
//                                        commentaarDomeinService.koppelIC(list, this.dossier.getId(), null, this.dossier.getId(), PlakDoel.ERIN, aBERedactioneelDocumentVersie.getInBewerkingDoor());
//                                    }
//
//                                    if (metadataResourceService.getCommentaarType(aRedactioneelDocumentVersie.getMetadata().getCommentaarType())
//                                            .isAangehaakt()) {
//                                        getBeCache().getExplicietToIndirectAangehaakt().add(rdv.getId());
//                                        for (OnderdeelVersie ov : rdvHelper.getExplicietOnderdeelVersies(rdv)) {
//                                            rdvHelper.removeExplicietOnderdeelVersie(rdv, ov);
//                                            rdvHelper.addExplicietOnderdeelVersie(rdv, ov);
//                                        }
//                                    }
//                                    rdv.save();
//                                    elem.addAttribute(ATTRIBUUT_ID, rdvHelper.getRedactioneelDocument(rdv).getMetadata().getPuid());
//                                    elem.addAttribute(ATTRIBUUT_REFTITEL, rdv.getMetadata().getInhoudstitel());
//                                }
//                            } else {
//                                rdvHelper.addInclusieRedactioneelDocument(
//                                        aRedactioneelDocumentVersie,
//                                        rdvHelper.getRedactioneelDocument(rdv), aBERedactioneelDocumentVersie
//                                                .getRegOnderdeelRefs().get(elem.attributeValue("id")).getVolgorde());
//                                if (metadataResourceService.getCommentaarType(
//                                                aRedactioneelDocumentVersie.getMetadata().getCommentaarType())
//                                        .isAangehaakt()) {
//                                    getBeCache().getExplicietToIndirectAangehaakt().add(rdv.getId());
//
//                                }
//                                elem.addAttribute("id", rdvHelper.getRedactioneelDocument(rdv).getMetadata().getPuid());
//                                elem.addAttribute("ref-titel", rdv.getMetadata().getInhoudstitel());
//                            }
//                        } else {
//                            // probeer href te resolven
//                            if (elem.attributeValue(ATTRIBUUT_REFTYPE).equals(OnderdeelrefType.COMMENTAAR.stringValue())) {
//                                Long objectId = queryLinkService.resolveObjectId(elem.attributeValue(ATTRIBUUT_HREF));
//                                if (objectId == null) {
//                                    String[] vars = new String[] { omschrijvingKort, elem.attributeValue(ATTRIBUUT_ID),
//                                            currentObject.getMetadata().getPuid(), elem.attributeValue(ATTRIBUUT_HREF),
//                                            this.filename };
//
//                                    if (IsCargoErrorSkip || IsCargoIIIImport) {
//                                        MessageFormat error131 = new MessageFormat(PumaErrorMessages.ERROR131);
//
//                                        // pas de posities aan in aBERedactioneelDocumentVersie.getRegOnderdeelRefs()
//                                        int volgorde = aBERedactioneelDocumentVersie.getRegOnderdeelRefs()
//                                                .get(elem.attributeValue(ATTRIBUUT_ID)).getVolgorde();
//                                        for (BERegOnderdeelRef ref : aBERedactioneelDocumentVersie
//                                                .getRegOnderdeelRefs().values()) {
//                                            if (ref.getVolgorde() > volgorde) {
//                                                ref.setVolgorde(ref.getVolgorde() - 1);
//                                            }
//                                        }
//                                        aBERedactioneelDocumentVersie.getRegOnderdeelRefs().remove(
//                                                elem.attributeValue(ATTRIBUUT_ID));
//
//                                        getBeCache().getWarningMessages().append(error131.format(vars));
//                                        elem.detach();
//
//                                        continue;
//                                    } else {
//                                        MessageFormat error113 = new MessageFormat(PumaErrorMessages.ERROR113);
//                                        throw new PumaException(error113.format(vars)
//                                                + " Unable to resolve commentaarref!");
//                                    }
//                                }
//
//                                CompanyDomeinObject<?> kdo = companyObjectFactory.getCompanyDomeinObject(elem.attributeValue(ATTRIBUUT_HREF));
//
//                                if (RedactioneelDocument.class.isAssignableFrom(kdo.getClass())) {
//                                    rd = (RedactioneelDocument) kdo;
//                                } else if (RedactioneelDocumentVersie.class.isAssignableFrom(kdo.getClass())) {
//                                    rd = (rdvHelper.getRedactioneelDocument((RedactioneelDocumentVersie) kdo));
//                                }
//
//                                if (rd != null) {
//                                    if (!StringUtils.equals(rd.getMetadata().getDossierId(), dossier.getMetadata()
//                                            .getPuid())
//                                            && !rd.getMetadata().getDossierIdsGekoppeld()
//                                                    .contains(dossier.getMetadata().getPuid())) {
//                                        // [WGJN] hier moeten we het desbetreffende document koppelen en inclusies
//                                        // aanleggen etc.!!!
//                                        /** Extra check op creatie=Ja */
//                                        CommentaarType commentaarType = metadataResourceService.getCommentaarType(
//                                                        rdHelper.getRedactioneelDocumentVersies(rd).get(0).getMetadata()
//                                                                .getCommentaarType());
//                                        if (!commentaarType.isCreatie()) {
//                                            String[] vars = new String[] { elem.attributeValue(ATTRIBUUT_ID),
//                                                    currentObject.getMetadata().getPuid(),
//                                                    elem.attributeValue(ATTRIBUUT_HREF), this.filename };
//                                            MessageFormat error113 = new MessageFormat(PumaErrorMessages.ERROR113);
//                                            throw new PumaException(error113.format(vars));
//                                        }
//
//                                        List<Long> list = new ArrayList<>();
//                                        list.add(rdHelper.getRedactioneelDocumentVersies(rd).get(0).getId());
//
//                                        if (IsCargoErrorSkip || IsCargoIIIImport) {
//                                            commentaarDomeinService.koppelRedactioneelDocumentDB(rd.getId(), this.dossier.getMetadata()
//                                                    .getPuid());
//                                        } else {
//                                            commentaarDomeinService.koppelIC(list, this.dossier.getId(), null, this.dossier.getId(), PlakDoel.ERIN, aBERedactioneelDocumentVersie.getInBewerkingDoor());
//                                        }
//                                    }
//                                    rdvHelper.addInclusieRedactioneelDocument(
//                                            aRedactioneelDocumentVersie,
//                                            rd,
//                                            aBERedactioneelDocumentVersie.getRegOnderdeelRefs()
//                                                    .get(elem.attributeValue(ATTRIBUUT_ID)).getVolgorde());
//                                    elem.addAttribute("id", rd.getMetadata().getPuid());
//                                    elem.addAttribute("ref-titel", rdHelper.getRedactioneelDocumentVersies(rd).get(0)
//                                            .getMetadata().getInhoudstitel());
//                                } else {
//                                    String[] vars = new String[] { elem.attributeValue(ATTRIBUUT_ID),
//                                            currentObject.getMetadata().getPuid(), elem.attributeValue(ATTRIBUUT_HREF),
//                                            this.filename };
//                                    MessageFormat error113 = new MessageFormat(PumaErrorMessages.ERROR113);
//                                    throw new PumaException(error113.format(vars));
//                                }
//                            } else { // vakliteratuurref
//                                Long objectId = queryLinkService.resolveObjectId(elem.attributeValue(ATTRIBUUT_HREF));
//
//                                if (objectId == null) {
//                                    String[] vars = new String[] { elem.attributeValue(ATTRIBUUT_ID),
//                                            currentObject.getMetadata().getPuid(), elem.attributeValue(ATTRIBUUT_HREF),
//                                            this.filename };
//                                    MessageFormat error113 = new MessageFormat(PumaErrorMessages.ERROR113);
//                                    throw new PumaException(error113.format(vars));
//                                }
//                                CompanyDomeinObject<?> kdo = companyObjectFactory.getCompanyDomeinObject(objectId);
//                                if (kdo == null) {
//                                    String[] vars = new String[] { elem.attributeValue(ATTRIBUUT_ID),
//                                            currentObject.getMetadata().getPuid(), elem.attributeValue(ATTRIBUUT_HREF),
//                                            this.filename };
//                                    MessageFormat error113 = new MessageFormat(PumaErrorMessages.ERROR113);
//                                    throw new PumaException(error113.format(vars));
//                                }
//
//                                if (RedactioneelDossier.class.isAssignableFrom(kdo.getClass())) {
//                                    rdvHelper.addInclusieRefCompanyDomeinObject(
//                                            aRedactioneelDocumentVersie,
//                                            (AbstractPersistableCompanyDomeinObject<?>) kdo,
//                                            aBERedactioneelDocumentVersie.getRegOnderdeelRefs()
//                                                    .get(elem.attributeValue(ATTRIBUUT_ID)).getVolgorde());
//                                    elem.addAttribute(ATTRIBUUT_ID, kdo.getMetadata().getPuid());
//                                    elem.addAttribute(ATTRIBUUT_REFTITEL, ((RedactioneelDossier) kdo).getMetadata()
//                                            .getVindplaats());
//                                } else if (NietPumaPublicatie.class.isAssignableFrom(kdo.getClass())) {
//                                    String[] vars = new String[] { elem.attributeValue(ATTRIBUUT_ID),
//                                            currentObject.getMetadata().getPuid(), elem.attributeValue(ATTRIBUUT_HREF),
//                                            this.filename };
//                                    MessageFormat error113 = new MessageFormat(PumaErrorMessages.ERROR113);
//                                    throw new PumaException(error113.format(vars));
//                                } else if (RedactioneelDocument.class.isAssignableFrom(kdo.getClass())) {
//                                    rd = (RedactioneelDocument) kdo;
//                                    if (!StringUtils.equals(rd.getMetadata().getDossierId(), dossier.getMetadata()
//                                            .getPuid())
//                                            && !rd.getMetadata().getDossierIdsGekoppeld()
//                                                    .contains(dossier.getMetadata().getPuid())) {
//                                        // [WGJN] hier moeten we het desbetreffende document koppelen en inclusies
//                                        // aanleggen etc.!!!
//                                        /* Extra check op creatie=Ja */
//                                        CommentaarType commentaarType = metadataResourceService.getCommentaarType(
//                                                        rdHelper.getRedactioneelDocumentVersies(rd).get(0).getMetadata()
//                                                                .getCommentaarType());
//                                        if (!commentaarType.isCreatie()) {
//                                            String[] vars = new String[] { elem.attributeValue(ATTRIBUUT_ID),
//                                                    currentObject.getMetadata().getPuid(),
//                                                    elem.attributeValue(ATTRIBUUT_HREF), this.filename };
//                                            MessageFormat error113 = new MessageFormat(PumaErrorMessages.ERROR113);
//                                            throw new PumaException(error113.format(vars));
//                                        }
//
//                                        List<Long> list = new ArrayList<>();
//                                        list.add(rdHelper.getRedactioneelDocumentVersies(rd).get(0).getId());
//                                        commentaarDomeinService.koppelIC(list, this.dossier.getId(), null, this.dossier.getId(), PlakDoel.ERIN, aBERedactioneelDocumentVersie.getInBewerkingDoor());
//
//                                    }
//                                    rdvHelper.addInclusieRedactioneelDocument(
//                                            aRedactioneelDocumentVersie,
//                                            rd,
//                                            aBERedactioneelDocumentVersie.getRegOnderdeelRefs()
//                                                    .get(elem.attributeValue(ATTRIBUUT_ID)).getVolgorde());
//                                    elem.addAttribute(ATTRIBUUT_ID, rd.getMetadata().getPuid());
//                                    elem.addAttribute(ATTRIBUUT_REFTITEL, rdHelper.getRedactioneelDocumentVersies(rd).get(0)
//                                            .getMetadata().getInhoudstitel());
//                                } else if (kdo instanceof RedactioneelDocumentVersie) {
//                                    rd = (rdvHelper.getRedactioneelDocument((RedactioneelDocumentVersie) kdo));
//                                    if (!StringUtils.equals(rd.getMetadata().getDossierId(), dossier.getMetadata()
//                                            .getPuid())
//                                            && !rd.getMetadata().getDossierIdsGekoppeld()
//                                                    .contains(dossier.getMetadata().getPuid())) {
//                                        // [WGJN] hier moeten we het desbetreffende document koppelen en inclusies
//                                        // aanleggen etc.!!!
//                                        /* Extra check op creatie=Ja */
//                                        CommentaarType commentaarType = metadataResourceService.getCommentaarType(
//                                                        ((RedactioneelDocumentVersie) kdo).getMetadata()
//                                                                .getCommentaarType());
//                                        if (!commentaarType.isCreatie()) {
//                                            String[] vars = new String[] { elem.attributeValue(ATTRIBUUT_ID),
//                                                    currentObject.getMetadata().getPuid(),
//                                                    elem.attributeValue(ATTRIBUUT_HREF), this.filename };
//                                            MessageFormat error113 = new MessageFormat(PumaErrorMessages.ERROR113);
//                                            throw new PumaException(error113.format(vars));
//                                        }
//
//                                        List<Long> list = new ArrayList<>();
//                                        list.add(kdo.getId());
//                                        commentaarDomeinService.koppelIC(list, this.dossier.getId(), null, this.dossier.getId(), PlakDoel.ERIN, aBERedactioneelDocumentVersie.getInBewerkingDoor());
//                                    }
//                                    rdvHelper.addInclusieRedactioneelDocument(
//                                            aRedactioneelDocumentVersie,
//                                            rd,
//                                            aBERedactioneelDocumentVersie.getRegOnderdeelRefs()
//                                                    .get(elem.attributeValue(ATTRIBUUT_ID)).getVolgorde());
//                                    elem.addAttribute(ATTRIBUUT_ID, rd.getMetadata().getPuid());
//                                    elem.addAttribute(ATTRIBUUT_REFTITEL, rdHelper.getRedactioneelDocumentVersies(rd).get(0)
//                                            .getMetadata().getInhoudstitel());
//                                } else {
//                                    String[] vars = new String[] { elem.attributeValue(ATTRIBUUT_ID),
//                                            currentObject.getMetadata().getPuid(), elem.attributeValue(ATTRIBUUT_HREF), this.filename };
//                                    MessageFormat error113 = new MessageFormat(PumaErrorMessages.ERROR113);
//                                    throw new PumaException(error113.format(vars));
//                                }
//                            }
//                        }
//                    } else {
//                        rdvHelper.addInclusieRedactioneelDocument(aRedactioneelDocumentVersie,rd, aBERedactioneelDocumentVersie
//                                .getRegOnderdeelRefs().get(elem.attributeValue(ATTRIBUUT_ID)).getVolgorde());
//                        elem.addAttribute(ATTRIBUUT_REFTITEL, rdHelper.getRedactioneelDocumentVersies(rd).get(0).getMetadata()
//                                .getInhoudstitel());
//                    }
//                }
//            } else if (elem.attributeValue(ATTRIBUUT_REFTYPE).equals(OnderdeelrefType.REGELINGONDERDEEL.stringValue())) {
//                CompanyDomeinObject<?> kdo_ro;
//                if (StringUtils.isNotEmpty(elem.attributeValue(ATTRIBUUT_HREF))) {
//                    Long objectId = queryLinkService.resolveObjectId(elem.attributeValue(ATTRIBUUT_HREF));
//
//                    /** Wanneer het company Acroniem niet bestaat een warningmessage opgooien. */
//                    if (objectId == null && (IsCargoErrorSkip || IsCargoIIIImport)) {
//                        MessageFormat error81 = new MessageFormat(PumaErrorMessages.ERROR81);
//                        getBeCache().getWarningMessages().append(
//                                error81.format(new String[] { elem.attributeValue(ATTRIBUUT_HREF) }));
//                        elem.detach();
//
//                        // pas de posities aan in aBERedactioneelDocumentVersie.getRegOnderdeelRefs()
//                        int volgorde = aBERedactioneelDocumentVersie.getRegOnderdeelRefs()
//                                .get(elem.attributeValue(ATTRIBUUT_ID)).getVolgorde();
//                        for (BERegOnderdeelRef ref : aBERedactioneelDocumentVersie.getRegOnderdeelRefs().values()) {
//                            if (ref.getVolgorde() > volgorde) {
//                                ref.setVolgorde(ref.getVolgorde() - 1);
//                            }
//                        }
//                        aBERedactioneelDocumentVersie.getRegOnderdeelRefs().remove(elem.attributeValue(ATTRIBUUT_ID));
//                        continue;
//                    } else {
//                        kdo_ro = companyObjectFactory.getCompanyDomeinObject(objectId);
//                    }
//                } else {
//                    kdo_ro = wetEnRegelgevingSearchService.getRegelingOnderdeel(elem.attributeValue(ATTRIBUUT_ID));
//                }
//                if (kdo_ro instanceof OnderdeelVersie) {
//                    RegelingOnderdeel ro = (ovHelper.getRegelingOnderdeel((OnderdeelVersie) kdo_ro));
//                    rdvHelper.addInclusieRefCompanyDomeinObject(aRedactioneelDocumentVersie,ro, aBERedactioneelDocumentVersie.getRegOnderdeelRefs().get(elem.attributeValue("id")).getVolgorde());
//                    elem.addAttribute(ATTRIBUUT_ID, ro.getMetadata().getPuid());
//                    elem.addAttribute(ATTRIBUUT_REFTITEL,roHelper.getOnderdeelVersies(ro).get(0).getMetadata().getCiteertitel());
//                } else if (kdo_ro instanceof RegelingOnderdeel) {
//                    RegelingOnderdeel ro = (RegelingOnderdeel) kdo_ro;
//                    rdvHelper.addInclusieRefCompanyDomeinObject(aRedactioneelDocumentVersie,ro, aBERedactioneelDocumentVersie
//                            .getRegOnderdeelRefs().get(elem.attributeValue(ATTRIBUUT_ID)).getVolgorde());
//                    elem.addAttribute(ATTRIBUUT_ID, ro.getMetadata().getPuid());
//                    elem.addAttribute(ATTRIBUUT_REFTITEL, roHelper.getOnderdeelVersies(ro).get(0).getMetadata().getCiteertitel());
//                } else if (IsCargoImport && kdo_ro instanceof Regeling) {
//                    Regeling ro = (Regeling) companyObjectFactory.getCompanyDomeinObject(elem.attributeValue(ATTRIBUUT_HREF));
//                    rdvHelper.addInclusieRefCompanyDomeinObject(aRedactioneelDocumentVersie,ro, aBERedactioneelDocumentVersie
//                            .getRegOnderdeelRefs().get(elem.attributeValue(ATTRIBUUT_ID)).getVolgorde());
//                    elem.addAttribute(ATTRIBUUT_ID, ro.getMetadata().getPuid());
//                    elem.addAttribute(ATTRIBUUT_REFTITEL, ro.getMetadata().getCiteerTitel().get(0));
//                } else if ((IsCargoErrorSkip || IsCargoIIIImport) && kdo_ro instanceof Regeling) {
//                    MessageFormat error81 = new MessageFormat(PumaErrorMessages.ERROR81);
//                    getBeCache().getWarningMessages().append(
//                            error81.format(new String[] { elem.attributeValue(ATTRIBUUT_HREF) }));
//                    elem.detach();
//
//                    // pas de posities aan in aBERedactioneelDocumentVersie.getRegOnderdeelRefs()
//                    int volgorde = aBERedactioneelDocumentVersie.getRegOnderdeelRefs().get(elem.attributeValue(ATTRIBUUT_ID))
//                            .getVolgorde();
//                    for (BERegOnderdeelRef ref : aBERedactioneelDocumentVersie.getRegOnderdeelRefs().values()) {
//                        if (ref.getVolgorde() > volgorde) {
//                            ref.setVolgorde(ref.getVolgorde() - 1);
//                        }
//                    }
//                    aBERedactioneelDocumentVersie.getRegOnderdeelRefs().remove(elem.attributeValue(ATTRIBUUT_ID));
//                    continue;
//                } else {
//                    MessageFormat error173 = new MessageFormat(PumaErrorMessages.ERROR173);
//                    throw new PumaException(error173.format(new String[] { elem.attributeValue(ATTRIBUUT_ID),
//                            currentObject.getMetadata().getPuid(), elem.attributeValue(ATTRIBUUT_HREF), filename }));
//                }
//            } else if (elem.attributeValue(ATTRIBUUT_REFTYPE).equals("regelingonderdeelversieref")) {
//                CompanyDomeinObject<AbstractCompanyMetadataObject> kdo = (CompanyDomeinObject<AbstractCompanyMetadataObject>) DefaultServiceLocator
//                        .getInstance().getCompanyObjectFactory().getCompanyDomeinObject(elem.attributeValue(ATTRIBUUT_HREF));
//
//                if (kdo == null) {
//                    MessageFormat error174 = new MessageFormat(PumaErrorMessages.ERROR174);
//                    throw new PumaException(error174.format(new String[] { elem.attributeValue(ATTRIBUUT_ID),
//                            currentObject.getMetadata().getPuid(), elem.attributeValue(ATTRIBUUT_HREF), filename }));
//                }
//            } else if (elem.attributeValue(ATTRIBUUT_REFTYPE).equals(OnderdeelrefType.REGELINGONDERDEELQUERY)) {
//                RedactioneelDocument rd = findRedactioneelDocumentDB(elem.attributeValue(ATTRIBUUT_ID));
//                if (rd != null) {
//                    rdvHelper.addInclusieRedactioneelDocument(aRedactioneelDocumentVersie,rd, aBERedactioneelDocumentVersie
//                            .getRegOnderdeelRefs().get(elem.attributeValue(ATTRIBUUT_ID)).getVolgorde());
//                }
//            }
//        }
//    }
//
//    @Override
//    public void visitBERedactioneelDocument(BERedactioneelDocument aBERedactioneelDocument) {
//        // this.beDomeinObject = aBERedactioneelDocument;
//
//        if (StringUtils.isNotEmpty(aBERedactioneelDocument.getProcesInfoVeld(BEProcesInfoVeld.IS_CONTEXT))
//                && Boolean.parseBoolean(aBERedactioneelDocument.getProcesInfoVeld(BEProcesInfoVeld.IS_CONTEXT))) {
//            return;
//        }
//
//        if (StringUtils.isNotBlank(aBERedactioneelDocument.getProcesInfoVeld(BEProcesInfoVeld.ORACLE_ICID))) {
//            // correctie oid
//        } else {
//            RedactioneelDocument aRedactioneelDocument = aBERedactioneelDocument.createRedactioneelDocument();
//            currentObject = aRedactioneelDocument;
//
//            getModifiedObjects().add(aRedactioneelDocument);
//            if (StringUtils.isNotBlank(aRedactioneelDocument.getMetadata().getDossierId())) {
//                aRedactioneelDocument.getMetadata().setDossierId(dossier.getMetadata().getPuid());
//            }
//        }
//    }
//
//    @Override
//    public void visitBEOnderdeelVersie(BEOnderdeelVersie aBEOnderdeelVersie) {
//        onderdeelVersieContextObject = true;
//        if (StringUtils.isNotBlank(aBEOnderdeelVersie.getProcesInfoVeld(BEProcesInfoVeld.ORACLE_ICID))) {
//            // bijwerken
//            OnderdeelVersie anOnderdeelVersie = (OnderdeelVersie) companyObjectFactory.getCompanyDomeinObject(
//                            Long.parseLong(aBEOnderdeelVersie.getProcesInfoVeld(BEProcesInfoVeld.ORACLE_ICID)));
//
//            this.currentOnderdeelVersie = anOnderdeelVersie;
//        } else {
//            MessageFormat error175 = new MessageFormat(PumaErrorMessages.ERROR175);
//            throw new PumaException(error175.format(new String[] { BEProcesInfoVeld.ORACLE_ICID }));
//        }
//    }
//
//    @Override
//    public void visitBEOutgoingSingularLink(BEOutgoingSingularLink anOutgoingSingularLink) throws PumaException {
//        if (currentObject != null) {
//            if (IsCargoErrorSkip || IsCargoIIIImport) {
//                try {
//                    Link aLink = beOutgoingSingularLinkDao.createLink(anOutgoingSingularLink);
//                    addLink(anOutgoingSingularLink.getBeDomeinObject(), aLink);
//                } catch (PumaException pe) {
//                    pe.printStackTrace();
//
//                    String omschrijvingKort = getUitgaveOmschrijving();
//
//                    if (anOutgoingSingularLink.getLinkCategory().getLinkType() == LinkType.JUR_VINDPLAATS_VERWIJZING
//                            || anOutgoingSingularLink.getLinkCategory().getLinkType() == LinkType.REGVERWIJZING
//                            || anOutgoingSingularLink.getLinkCategory().getLinkType() == LinkType.EXTERNE_VERWIJZING) {
//
//                            removeAnchor(currentObject.getIC().getContentDocument(), anOutgoingSingularLink.getSourceAnchorWithinContent());
//
//                        if (pe.getErrorCode() == 134 || pe.getErrorCode() == 135) {
//                            getBeCache().getWarningMessages().append(pe.getMessage()).append(" in file [").append(this.filename).append("]\n");
//                        } else {
//                            String[] vars = new String[] { omschrijvingKort, anOutgoingSingularLink.getQueryLink(),
//                                    this.dossier.getMetadata().getInhoudTitel(),
//                                    anOutgoingSingularLink.getLinkCategory().getLinkType().toString(), this.filename };
//
//                            MessageFormat error111 = new MessageFormat(PumaErrorMessages.ERROR111);
//                            getBeCache().getWarningMessages().append(error111.format(vars));
//                            getBeCache().getWarningMessages().append(pe.getMessage());
//                            if (pe.getCause() != null) {
//                                getBeCache().getWarningMessages().append(pe.getCause().toString());
//                            }
//                        }
//                    } else {
//                        throw pe;
//                    }
//                }
//            } else {
//                Link aLink = beOutgoingSingularLinkDao.createLink(anOutgoingSingularLink);
//                addLink(anOutgoingSingularLink.getBeDomeinObject(),aLink);
//            }
//        }
//    }
//
//    @Override
//    public void visitBEOutgoingRangeLink(BEOutgoingRangeLink anOutgoingRangeLink) throws PumaException {
//        if (currentObject != null) {
//            if (IsCargoErrorSkip || IsCargoIIIImport) {
//                try {
//                    List<Link> aLink = anOutgoingRangeLink.createLinks();
//                    addLink(aLink);
//                } catch (PumaException pe) {
//                    if (anOutgoingRangeLink.getLinkCategory().getLinkType() == LinkType.REGVERWIJZING) {
//
//                        removeAnchor(currentObject.getIC().getContentDocument(), anOutgoingRangeLink.getSourceAnchorWithinContent());
//
//                        String omschrijvingKort = getUitgaveOmschrijving();
//
//                        String[] vars = new String[] { omschrijvingKort, this.dossier.getMetadata().getInhoudTitel(),
//                                anOutgoingRangeLink.getQueryLinkStart(), anOutgoingRangeLink.getQueryLinkEnd(),
//                                this.filename };
//
//                        MessageFormat error112 = new MessageFormat(PumaErrorMessages.ERROR112);
//                        getBeCache().getWarningMessages().append(error112.format(vars));
//                    } else {
//                        throw pe;
//                    }
//                }
//            } else {
//                List<Link> aLink = anOutgoingRangeLink.createLinks();
//                addLink(aLink);
//            }
//        }
//    }
//
//    private void addLink(List<Link> linkList) {
//        if (linkList.isEmpty() || linkList.size() != 2) {
//            MessageFormat error100 = new MessageFormat(PumaErrorMessages.ERROR100);
//            throw new PumaException(error100.format(new String[] { currentObject.getClass().getName() }));
//        }
//
//        if (linkList.get(0).getLinkCategoryEnum() == LinkCategoryEnum.WR_VERWIJZING_LINK) {
//            String omschrijvingKort = getUitgaveOmschrijving();
//
//            Link aLink = linkList.get(0);
//
//            DefaultICLink icLink = new DefaultICLink();
//            icLink.setLinkType(LinkType.REGVERWIJZING);
//            icLink.getSource().setElementId(aLink.getStartBinding().getPointers()[0].getAnchorId());
//            icLink.setIc(currentObject.getIC());
//            icLink.getDestination().setQueryLink(aLink.getEndBinding().getPointers()[0].getQueryLink().toString());
//
//            if (aLink.getEndBinding().getPointers()[0].getObjectId() == 0) {
//                String[] vars = new String[] { omschrijvingKort, aLink.getLinkCategoryEnum().toString(),
//                        currentObject.getMetadata().getPuid(), this.dossier.getMetadata().getInhoudTitel(),
//                        aLink.getEndBinding().getPointers()[0].getQueryLink().toString(), this.filename };
//
//                MessageFormat error101 = new MessageFormat(PumaErrorMessages.ERROR101);
//                throw new PumaException(error101.format(vars));
//            }
//
//            CompanyDomeinObject<?> kdo = null;
//            kdo = companyObjectFactory.getCompanyDomeinObject(aLink.getEndBinding().getPointers()[0].getObjectId());
//
//            if (kdo == null) {
//                String[] vars = new String[] { omschrijvingKort, aLink.getLinkCategoryEnum().toString(),
//                        currentObject.getMetadata().getPuid(), this.dossier.getMetadata().getInhoudTitel(),
//                        aLink.getEndBinding().getPointers()[0].getQueryLink().toString(), this.filename };
//
//                MessageFormat error101 = new MessageFormat(PumaErrorMessages.ERROR101);
//                throw new PumaException(error101.format(vars));
//            }
//
//            icLink.getDestination().setIc(kdo.getIC());
//            icLink.getDestination().setElementId((String) kdo.getMetadata().getAttribute(BEMetadataConstants.PUID));
//
//            CreateLinkUtil.resolveParametersFromQueryLink(aLink, icLink);
//
//            aLink = linkList.get(1);
//            icLink.setDestinationEnd(new DefaultICLinkPointer());
//            icLink.getDestinationEnd().setQueryLink(aLink.getEndBinding().getPointers()[0].getQueryLink().toString());
//
//            kdo = null;
//            kdo = companyObjectFactory.getCompanyDomeinObject(aLink.getEndBinding().getPointers()[0].getObjectId());
//
//            if (kdo == null) {
//                String[] vars = new String[] { omschrijvingKort, aLink.getLinkCategoryEnum().toString(),
//                        currentObject.getMetadata().getPuid(), this.dossier.getMetadata().getInhoudTitel(),
//                        aLink.getEndBinding().getPointers()[0].getQueryLink().toString(), this.filename };
//
//                MessageFormat error101 = new MessageFormat(PumaErrorMessages.ERROR101);
//                throw new PumaException(error101.format(vars));
//            }
//
//            icLink.getDestinationEnd().setIc(kdo.getIC());
//            icLink.getDestinationEnd().setElementId((String) kdo.getMetadata().getAttribute(BEMetadataConstants.PUID));
//
//            CreateLinkUtil.resolveParametersFromQueryLink(aLink, icLink, true);
//
//            icLink.addLinksToReferencedICs();
//
//            if (currentObject instanceof RedactioneelDocumentVersie) {
//                ((RedactioneelDocumentVersie) currentObject).addLink(icLink);
//            } else {
//                String[] vars = new String[] { omschrijvingKort, aLink.getLinkCategoryEnum().toString(),
//                        currentObject.getMetadata().getPuid(), this.dossier.getMetadata().getInhoudTitel(),
//                        aLink.getEndBinding().getPointers()[0].getQueryLink().toString(), this.filename };
//
//                MessageFormat error101 = new MessageFormat(PumaErrorMessages.ERROR101);
//                throw new PumaException(error101.format(vars));
//            }
//        } else {
//            String[] vars = new String[] { linkList.get(0).getLinkCategoryEnum().toString(),
//                    currentObject.getMetadata().getPuid(),
//                    linkList.get(0).getEndBinding().getPointers()[0].getQueryLink().toString(), this.filename };
//
//            MessageFormat error110 = new MessageFormat(PumaErrorMessages.ERROR110);
//            throw new PumaException(error110.format(vars));
//        }
//    }
//
//    /***
//     * Haal de omschrijving bij een uitgave op.
//     *
//     * @return
//     */
//    private String getUitgaveOmschrijving() {
//        Uitgave uitgave = metadataResourceService.getUitgave(this.dossier.getMetadata().getUitgave());
//        String omschrijvingKort = null;
//        if (uitgave != null) {
//            omschrijvingKort = uitgave.getOmschrijvingKort();
//        } else {
//            /** Slechts eenmaal printen in de log. */
//            if (!this.uitgaveThrown) {
//                String message = "Uitgave onbekend [" + this.dossier.getMetadata().getUitgave() + "]";
//                getBeCache().getWarningMessages().append(message);
//                this.uitgaveThrown = true;
//            }
//            omschrijvingKort = "Onbekend";
//        }
//        return omschrijvingKort;
//    }
//
//    @SuppressWarnings("unchecked")
//    private void addLink(BEDomeinObject beDomeinObject, Link aLink) throws PumaException {
//        String omschrijvingKort = getUitgaveOmschrijving();
//
//        if (aLink.getLinkCategoryEnum() == LinkCategoryEnum.COM_EXPLICIET_LINK) {
//            // FIXME [WGJN]: Toegevoegd voor CARGO
//            if (!IsCargoImport) {
//                if (aLink.getEndBinding().getPointers()[0].getObjectId() == 0) {
//                    if (IsCargoErrorSkip || IsCargoIIIImport) {
//                        // resolve to object
//
//                        Long objectId = queryLinkService.resolveObjectId(
//                                StringUtils.substringBefore(aLink.getEndBinding().getPointers()[0].getQueryLink()
//                                        .toString(), "&"));
//                        if (objectId == null) {
//
//                            String[] vars = new String[] { omschrijvingKort, aLink.getLinkCategoryEnum().toString(),
//                                     currentObject!=null?currentObject.getMetadata().getPuid():beDomeinObject.getPuid(),
//                                    this.dossier.getMetadata().getInhoudTitel(),
//                                    aLink.getEndBinding().getPointers()[0].getQueryLink().toString(), this.filename };
//
//                            MessageFormat error101 = new MessageFormat(PumaErrorMessages.ERROR101);
//                            throw new PumaException(error101.format(vars));
//                        } else {
//                            String[] vars = new String[] { omschrijvingKort, aLink.getLinkCategoryEnum().toString(),
//                                    currentObject!=null?currentObject.getMetadata().getPuid():beDomeinObject.getPuid(),
//                                    this.dossier.getMetadata().getInhoudTitel(),
//                                    aLink.getEndBinding().getPointers()[0].getQueryLink().toString(), this.filename };
//
//                            MessageFormat error101 = new MessageFormat(PumaErrorMessages.ERROR101);
//                            getBeCache().getWarningMessages().append(error101.format(vars));
//                            aLink.getEndBinding().getPointers()[0].setObjectId(objectId);
//                        }
//                    } else {
//                        String[] vars = new String[] { omschrijvingKort, aLink.getLinkCategoryEnum().toString(),
//                                currentObject.getMetadata().getPuid(),
//                                this.dossier.getMetadata().getInhoudTitel(),
//                                aLink.getEndBinding().getPointers()[0].getQueryLink().toString(), this.filename };
//
//                        MessageFormat error101 = new MessageFormat(PumaErrorMessages.ERROR101);
//                        throw new PumaException(error101.format(vars));
//                    }
//                }
//
//                CompanyDomeinObject<?> kdo = companyObjectFactory.getCompanyDomeinObject(aLink.getEndBinding().getPointers()[0].getObjectId());
//                if (kdo == null) {
//                    String[] vars = new String[] { omschrijvingKort, aLink.getLinkCategoryEnum().toString(),
//                            currentObject.getMetadata().getPuid(), this.dossier.getMetadata().getInhoudTitel(),
//                            aLink.getEndBinding().getPointers()[0].getQueryLink().toString(), this.filename };
//
//                    MessageFormat error101 = new MessageFormat(PumaErrorMessages.ERROR101);
//                    throw new PumaException(error101.format(vars));
//                }
//                RedactioneelDocumentVersie aCommentaar = (RedactioneelDocumentVersie) currentObject;
//
//                if (beDomeinObject.getParent() == null && aCommentaar != null && !rdvHelper.getExplicietOnderdeelVersies(aCommentaar).contains(kdo)) {
//                    if (IsCargoErrorSkip || IsCargoIIIImport) {
//                        ICRelation relation = new DefaultICRelation();
//                        relation.setICRelationType(ICRelationType.COMMENTAAROP);
//                        relation.setInboundIC(aCommentaar.getIC());
//                        relation.setOutboundIC(kdo.getIC());
//                        icRelationStorageService.checkIn(relation);
//                    } else {
//                        rdvHelper.addExplicietOnderdeelVersie(aCommentaar,(OnderdeelVersie) kdo);
//                    }
//                    aCommentaar.getMetadata().setCompanyAcroniem(
//                            ((OnderdeelVersie) kdo).getMetadata().getCompanyAcroniem());
//                    rdvHelper.getRedactioneelDocument(aCommentaar).getMetadata()
//                            .setCompanyAcroniem(((OnderdeelVersie) kdo).getMetadata().getCompanyAcroniem());
//                }
//                // TBV Cargo eerste referentie naar explicietlink vasthouden in onderdeelversie.
//                if(IsCargoImport || IsCargoIIIImport) {
//                    if (this.currentOnderdeelVersie == null) {
//                        this.currentOnderdeelVersie = (OnderdeelVersie) kdo;
//                    }
//                } else {
//                    this.currentOnderdeelVersie = (OnderdeelVersie) kdo;
//                }
//            }
//        } else if (aLink.getLinkCategoryEnum() == LinkCategoryEnum.WR_VERWIJZING_LINK) {
//            DefaultICLink icLink = new DefaultICLink();
//            icLink.setIc(currentObject.getIC());
//            icLink.setLinkType(LinkType.REGVERWIJZING);
//            icLink.getSource().setElementId(aLink.getStartBinding().getPointers()[0].getAnchorId());
//            icLink.getDestination().setQueryLink(aLink.getEndBinding().getPointers()[0].getQueryLink().toString());
//
//            if (aLink.getEndBinding().getPointers()[0].getObjectId() == 0) {
//                String[] vars = new String[] { omschrijvingKort, aLink.getLinkCategoryEnum().toString(),
//                        currentObject.getMetadata().getPuid(), this.dossier.getMetadata().getInhoudTitel(),
//                        aLink.getEndBinding().getPointers()[0].getQueryLink().toString(), this.filename };
//
//                MessageFormat error101 = new MessageFormat(PumaErrorMessages.ERROR101);
//                throw new PumaException(error101.format(vars));
//            }
//            CompanyDomeinObject<?> kdo = null;
//            kdo = companyObjectFactory.getCompanyDomeinObject(aLink.getEndBinding().getPointers()[0].getObjectId());
//            if (kdo == null) {
//                String[] vars = new String[] { omschrijvingKort, aLink.getLinkCategoryEnum().toString(),
//                        currentObject.getMetadata().getPuid(), this.dossier.getMetadata().getInhoudTitel(),
//                        aLink.getEndBinding().getPointers()[0].getQueryLink().toString(), this.filename };
//
//                MessageFormat error101 = new MessageFormat(PumaErrorMessages.ERROR101);
//                throw new PumaException(error101.format(vars));
//            }
//            icLink.getDestination().setIc(kdo.getIC());
//            icLink.getDestination().setElementId(kdo.getMetadata().getPuid());
//
//            CreateLinkUtil.resolveParametersFromQueryLink(aLink, icLink);
//
//            icLink.addLinksToReferencedICs();
//
//            if (currentObject instanceof RedactioneelDocumentVersie) {
//                ((RedactioneelDocumentVersie) currentObject).addLink(icLink);
//            } else {
//                String[] vars = new String[] { omschrijvingKort, aLink.getLinkCategoryEnum().toString(),
//                        currentObject.getMetadata().getPuid(), this.dossier.getMetadata().getInhoudTitel(),
//                        aLink.getEndBinding().getPointers()[0].getQueryLink().toString(), this.filename };
//
//                MessageFormat error101 = new MessageFormat(PumaErrorMessages.ERROR101);
//                throw new PumaException(error101.format(vars));
//            }
//        } else if (aLink.getLinkCategoryEnum() == LinkCategoryEnum.WR_HISTORIE_LINK) {
//            CompanyDomeinObject<?> kdo = companyObjectFactory.getCompanyDomeinObject(aLink.getEndBinding().getPointers()[0].getObjectId());
//            if (kdo == null) {
//                String[] vars = new String[] { omschrijvingKort, aLink.getLinkCategoryEnum().toString(),
//                        currentObject.getMetadata().getPuid(), this.dossier.getMetadata().getInhoudTitel(),
//                        aLink.getEndBinding().getPointers()[0].getQueryLink().toString(), this.filename };
//
//                MessageFormat error101 = new MessageFormat(PumaErrorMessages.ERROR101);
//                throw new PumaException(error101.format(vars));
//            }
//            RedactioneelDocumentVersie rdv = (RedactioneelDocumentVersie) kdo;
//            if (currentObject instanceof RedactioneelDocumentVersie) {
//                RedactioneelDocumentVersie currentRdv = (RedactioneelDocumentVersie) currentObject;
//                List<RedactioneelDocumentVersie> toekomstigeRdvs = rdvHelper.getVolgendeHistorischeDocumenten(rdv);
//                if (toekomstigeRdvs.size() > 0) {
//                    for (RedactioneelDocumentVersie tRdv : toekomstigeRdvs) {
//                        log.debug("toekomstige versie " + tRdv.getId() + " gevonden voor historielink target "
//                                + "deze historielink word verplaatst naar de nieuwe in te checken versie "
//                                + currentRdv.getId());
//                        rdvHelper.removeHistorischeVersie(tRdv,rdv);
//                        rdvHelper.addHistorischeVersie(tRdv,currentRdv);
//                        tRdv.save();
//                    }
//                }
//                rdvHelper.addHistorischeVersie(currentRdv,rdv);
//            } else {
//                String[] vars = new String[] { omschrijvingKort, aLink.getLinkCategoryEnum().toString(),
//                        currentObject.getMetadata().getPuid(), this.dossier.getMetadata().getInhoudTitel(),
//                        aLink.getEndBinding().getPointers()[0].getQueryLink().toString(), this.filename };
//
//                MessageFormat error101 = new MessageFormat(PumaErrorMessages.ERROR101);
//                throw new PumaException(error101.format(vars));
//            }
//        } else if (aLink.getLinkCategoryEnum() == LinkCategoryEnum.JUR_VINDPLAATSVERWIJZING_LINK) {
//            DefaultICLink icLink = new DefaultICLink();
//            icLink.setLinkType(LinkType.JUR_VINDPLAATS_VERWIJZING);
//            icLink.getSource().setElementId(aLink.getStartBinding().getPointers()[0].getAnchorId());
//
//            icLink.setIc(currentObject.getIC());
//            icLink.getDestination().setQueryLink(aLink.getEndBinding().getPointers()[0].getQueryLink().toString());
//
//            CreateLinkUtil.resolveParametersFromQueryLink(aLink, icLink);
//
//            QueryLinkParser qlp = new QueryLinkParser();
//            QueryLink ql = qlp.parse(icLink.getDestination().getQueryLink());
//
//            RedactioneelDossier rd = null;
//            NietPumaPublicatie npp = null;
//
//            if (ql.getParameters().get(QuerylinkTokens.VINDPLAATS) != null) {
//                String vindplaats = ql.getParameters().get(QuerylinkTokens.VINDPLAATS).get(0);
//                rd = jurisprudentieDomeinService.getPumaPublicatie(vindplaats);
//                npp = jurisprudentieDomeinService.getNietPumaPublicatie(vindplaats);
//
//                if (createDummyVindplaats && rd == null && npp == null) {
//                    if (!NietPumaPublicatieManager.getInstance().nietPumaPublicatieValid(vindplaats)) {
//                        String[] vars = { aLink.getEndBinding().getPointers()[0].getQueryLink().toString(), vindplaats };
//
//                        MessageFormat error103 = new MessageFormat(PumaErrorMessages.ERROR103);
//                        throw new PumaException(error103.format(vars));
//                    }
//                    NietPumaPublicatieManager.getInstance().createNietPumaPublicatie(vindplaats, null, true);
//
//                    npp = jurisprudentieDomeinService.getNietPumaPublicatie(vindplaats);
//                    icLink.getDestination().setIc(npp.getIC());
//                    icLink.getDestination().setElementId(npp.getMetadata().getPuid());
//                } else if (rd != null) {
//                    icLink.getDestination().setIc(rd.getIC());
//                    icLink.getDestination().setElementId(rd.getMetadata().getPuid());
//                } else if (npp != null) {
//                    icLink.getDestination().setIc(npp.getIC());
//                    icLink.getDestination().setElementId(npp.getMetadata().getPuid());
//                } else if (aLink.getEndBinding().getPointers()[0].getObjectId() == 0) {
//                    MessageFormat error103 = new MessageFormat(PumaErrorMessages.ERROR103);
//                    throw new PumaException(error103.format(new String[] { aLink.getEndBinding().getPointers()[0]
//                            .getQueryLink().toString() }));
//                } else {
//                    CompanyDomeinObject<?> vpl = companyObjectFactory.getCompanyDomeinObject(aLink.getEndBinding().getPointers()[0].getObjectId());
//                    icLink.getDestination().setIc(vpl.getIC());
//                    icLink.getDestination().setElementId(vpl.getMetadata().getPuid());
//                }
//            } else {
//                String puid = ql.getParameters().get(QuerylinkTokens.PUID).get(0);
//                rd = jurisprudentieDomeinService.getRedactioneelDossierByPuid(puid);
//                if (rd != null) {
//                    icLink.getDestination().setIc(rd.getIC());
//                    icLink.getDestination().setElementId(rd.getMetadata().getPuid());
//                } else if (aLink.getEndBinding().getPointers()[0].getObjectId() == 0) {
//                    MessageFormat error103 = new MessageFormat(PumaErrorMessages.ERROR103);
//                    throw new PumaException(error103.format(new String[] { aLink.getEndBinding().getPointers()[0]
//                            .getQueryLink().toString() }));
//                } else {
//                    CompanyDomeinObject<?> vpl = companyObjectFactory.getCompanyDomeinObject(aLink.getEndBinding().getPointers()[0].getObjectId());
//                    icLink.getDestination().setIc(vpl.getIC());
//                    icLink.getDestination().setElementId(vpl.getMetadata().getPuid());
//                }
//            }
//
//            icLink.addLinksToReferencedICs();
//            if (currentObject instanceof RedactioneelDocumentVersie) {
//                ((RedactioneelDocumentVersie) currentObject).addLink(icLink);
//            } else {
//                String[] vars = new String[] { aLink.getLinkCategoryEnum().toString(),
//                        currentObject.getClass().getName() };
//                MessageFormat error102 = new MessageFormat(PumaErrorMessages.ERROR102);
//                throw new PumaException(error102.format(vars));
//            }
//        } else if (aLink.getLinkCategoryEnum() == LinkCategoryEnum.AFBINCLUSIE_LINK) {
//            DefaultICLink icLink = new DefaultICLink();
//            icLink.setIc(currentObject.getIC());
//            icLink.setLinkType(LinkType.AFBINCLUSIE);
//
//            icLink.getSource().setElementId(aLink.getStartBinding().getPointers()[0].getAnchorId());
//            icLink.getDestination().setQueryLink(aLink.getEndBinding().getPointers()[0].getQueryLink().toString());
//
//            icLink.getDestination().setIc(icService.getIC(aLink.getEndBinding().getPointers()[0].getObjectId()));
//            icLink.getDestination().setElementId(null);
//
//            CreateLinkUtil.resolveParametersFromQueryLink(aLink, icLink);
//
//            icLink.addLinksToReferencedICs();
//            if (currentObject instanceof RedactioneelDocumentVersie) {
//                ((RedactioneelDocumentVersie) currentObject).addLink(icLink);
//            } else {
//                // was 105
//                String[] vars = new String[] { omschrijvingKort, aLink.getLinkCategoryEnum().toString(),
//                        currentObject.getMetadata().getPuid(), this.dossier.getMetadata().getInhoudTitel(),
//                        aLink.getEndBinding().getPointers()[0].getQueryLink().toString(), this.filename };
//
//                MessageFormat error101 = new MessageFormat(PumaErrorMessages.ERROR101);
//                throw new PumaException(error101.format(vars));
//            }
//        } else if (aLink.getLinkCategoryEnum() == LinkCategoryEnum.VL_COMTEKST_VERWIJZING) {
//            DefaultICLink icLink = new DefaultICLink();
//            CompanyDomeinObject<?> kdo = null;
//
//            long objectId = aLink.getEndBinding().getPointers()[0].getObjectId();
//            if (objectId != 0L) {
//                kdo = companyObjectFactory.getCompanyDomeinObject(objectId);
//            }
//
//            if (kdo == null) {
//                if (!IsCargoErrorSkip && !IsCargoIIIImport) {
//                    // was 107
//                    String[] vars = new String[] { omschrijvingKort, aLink.getLinkCategoryEnum().toString(),
//                            currentObject.getMetadata().getPuid(), this.dossier.getMetadata().getInhoudTitel(),
//                            aLink.getEndBinding().getPointers()[0].getQueryLink().toString(), this.filename };
//
//                    MessageFormat error101 = new MessageFormat(PumaErrorMessages.ERROR101);
//                    throw new PumaException(error101.format(vars));
//                } else {
//                    /** comtekst verwijzigingen resolven naar dummy dossier. */
//                    Dossier dummyDossier = (Dossier) companyObjectFactory
//                            .getCompanyDomeinObject(10000L);
//                    icLink.setLinkType(LinkType.VL_COMTEKST_VERWIJZING);
//                    icLink.getDestination().setQueryLink(
//                            aLink.getEndBinding().getPointers()[0].getQueryLink().toString());
//                    icLink.getSource().setElementId(aLink.getStartBinding().getPointers()[0].getAnchorId());
//                    icLink.setIc(currentObject.getIC());
//                    icLink.getDestination().setIc(dummyDossier.getIC());
//                    icLink.getDestination().setElementId(dummyDossier.getMetadata().getPuid());
//
//                    CreateLinkUtil.resolveParametersFromQueryLink(aLink, icLink);
//                }
//            } else {
//                String elementIcId = null;
//                // controleer of verwijzing naar zichzelf verwijst !!!
//                if (aLink.getEndBinding().getPointers()[0].getObjectId() == 0) {
//                    QueryLinkParser qlp = new QueryLinkParser();
//                    QueryLink ql = qlp.parse(aLink.getEndBinding().getPointers()[0].getQueryLink().toString());
//                    String icpuid = ql.getParameters().get(QuerylinkTokens.PUID).get(0);
//
//                    if (currentObject.getMetadata().getPuid().equals(icpuid)
//                            && ((ql.getParameters().get(QuerylinkTokens.ELEMENT_ID) == null) || (ql.getParameters()
//                        .get(QuerylinkTokens.ELEMENT_ID).isEmpty()))) {
//                        String[] vars = { aLink.getLinkCategoryEnum().toString(),
//                                currentObject.getMetadata().getPuid(),
//                                aLink.getEndBinding().getPointers()[0].getQueryLink().toString() };
//                        MessageFormat error105 = new MessageFormat(PumaErrorMessages.ERROR105);
//                        throw new PumaException(error105.format(vars));
//                    } else if (currentObject.getMetadata().getPuid().equals(icpuid)) {
//                        elementIcId = ql.getParameters().get(QuerylinkTokens.ELEMENT_ID).get(0);
//                    }
//
//                    if (kdo instanceof RedactioneelDocumentVersie) {
//                        kdo = (rdvHelper.getRedactioneelDocument((RedactioneelDocumentVersie) kdo));
//                    }
//                }
//                icLink.setLinkType(LinkType.VL_COMTEKST_VERWIJZING);
//                icLink.getDestination().setQueryLink(aLink.getEndBinding().getPointers()[0].getQueryLink().toString());
//                icLink.getSource().setElementId(aLink.getStartBinding().getPointers()[0].getAnchorId());
//                icLink.setIc(currentObject.getIC());
//                icLink.getDestination().setIc(kdo.getIC());
//                icLink.getDestination().setElementId(elementIcId == null ? kdo.getMetadata().getPuid() : elementIcId);
//
//                CreateLinkUtil.resolveParametersFromQueryLink(aLink, icLink);
//            }
//            icLink.addLinksToReferencedICs();
//
//            if (currentObject instanceof RedactioneelDocumentVersie) {
//                ((RedactioneelDocumentVersie) currentObject).addLink(icLink);
//            } else {
//                // was 107
//                String[] vars = new String[] { omschrijvingKort, aLink.getLinkCategoryEnum().toString(),
//                        currentObject.getMetadata().getPuid(), this.dossier.getMetadata().getInhoudTitel(),
//                        aLink.getEndBinding().getPointers()[0].getQueryLink().toString(), this.filename };
//
//                MessageFormat error101 = new MessageFormat(PumaErrorMessages.ERROR101);
//                throw new PumaException(error101.format(vars));
//            }
//        } else {
//
//            /* new facility to process links */
//            Boolean processed = linkProcessor.execute(new LinkContext(currentObject, aLink),
//                    LiteratureLinkStrategy.class, LabelLinkStrategy.class, ExterneVerwijzingLinkStrategy.class,
//                    JurisprudenceLjnVerwijzingLinkStrategy.class, JurisprudenceUitspraakVerwijzingLinkStrategy.class,
//                    JurisprudenceEcliVerwijzingLinkStrategy.class, InvalidLinkStrategy.class);
//
//            if (!processed) {
//                // was 107
//                String[] vars = { omschrijvingKort, aLink.getLinkCategoryEnum().toString(),
//                        currentObject.getMetadata().getPuid(), this.dossier.getMetadata().getInhoudTitel(),
//                        aLink.getEndBinding().getPointers()[0].getQueryLink().toString(), this.filename };
//
//                MessageFormat error101 = new MessageFormat(PumaErrorMessages.ERROR101);
//                throw new PumaException(error101.format(vars));
//            }
//        }
//    }
//
//    private void validateIfLocked(CompanyDomeinObject<?> companyDomeinObject, BEDomeinObject beDomeinObject) throws PumaException {
//        String beUser = beDomeinObject.getInBewerkingDoor();
//        String domainUser = companyDomeinObject.getMetadata().getInBewerkingDoor();
//        String flow = companyDomeinObject.getMetadata().getBewerkingFlow();
//
//        // validate if locked and if locked users are the same
//        if (beDomeinObject.isContext()) {
//            return;
//        } else if (beUser == null) {
//            // beDomainObject is additional content for info, no edits done
//            MessageFormat error400 = new MessageFormat(PumaErrorMessages.ERROR400);
//            throw new PumaException(error400.format(new String[] { beDomeinObject.getPuid() }));
//        } else if (StringUtils.isBlank(domainUser)) {
//            // beDomainObject is locked, but not in backend
//            MessageFormat error401 = new MessageFormat(PumaErrorMessages.ERROR401);
//            throw new PumaException(error401.format(new String[] { beUser, companyDomeinObject.getId().toString() }));
//        } else if (flow != null && flow.contains(ActionSource.COMPANY_CREATOR_TEXT)) {
//            // Skip the user check for Company Creator flows
//            return;
//        } else if (!beUser.equals(domainUser)) {
//            // users don't match
//            MessageFormat error402 = new MessageFormat(PumaErrorMessages.ERROR402);
//            throw new PumaException(error402.format(new String[] { beUser, domainUser, companyDomeinObject.getId().toString() }));
//        }
//    }
//
//    private void validatePuid(CompanyDomeinObject<?> companyDomeinObject, BEDomeinObject beDomeinObject)
//            throws PumaException {
//        if (!companyDomeinObject.getMetadata().getPuid().equals(beDomeinObject.getPuid())) {
//            MessageFormat error403 = new MessageFormat(PumaErrorMessages.ERROR403);
//            throw new PumaException(error403.format(new String[] { beDomeinObject.getPuid(),
//                    companyDomeinObject.getMetadata().getPuid() }));
//        }
//    }
//
//    private RedactioneelDocumentVersie findRedactioneelDocumentVersieDB(String aPuid) {
//        return commentaarSearchService.getCommentaarByPuid(aPuid);
//    }
//
//    private RedactioneelDocument findRedactioneelDocumentDB(String aPuid) {
//        return commentaarSearchService.getRedactioneelDocument(aPuid);
//    }
//
//
//}
