// Authentication Middleware
module.exports = function(req, res, next) {
    const token = req.headers['authorization'];
    if (!token) return res.status(401).json({ error: 'Access Denied: Token Missing' });
    next();
};
